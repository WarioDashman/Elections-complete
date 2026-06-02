package com.sem3_5.elections.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sem3_5.elections.dto.DebateResponse;
import com.sem3_5.elections.dto.FractieResponse;
import com.sem3_5.elections.dto.TkCommitteeResponse;
import com.sem3_5.elections.dto.TkNevenfunctieResponse;
import com.sem3_5.elections.dto.TkPersonProfileResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles all live data calls to the Tweede Kamer OData API.
 * Combines debate, fractie and MP-profile lookups in one place
 * since they all talk to the same external service.
 *
 * Implements {@link DebateService}, {@link FractieService} and
 * {@link TweedeKamerPersonService} so the existing controller
 * does not need to change.
 */
@Service
public class TweedeKamerServiceImpl implements DebateService, FractieService, TweedeKamerPersonService {

    private static final Logger log = LoggerFactory.getLogger(TweedeKamerServiceImpl.class);
    private static final String TK_BASE = "https://gegevensmagazijn.tweedekamer.nl/OData/v4/2.0";
    private static final long CACHE_TTL = 60 * 60 * 1000L; // 1 hour

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Debate cache
    private List<DebateResponse> debatesCache = null;
    private long debatesCacheTime = 0;

    // Fractie cache
    private List<FractieResponse> fractiesCache = null;
    private long fractiesCacheTime = 0;

    // Person cache — MP data rarely changes so we keep it for the lifetime of the session
    private final Map<String, TkPersonProfileResponse> personCache = new HashMap<>();

    // ── Debates ────────────────────────────────────────────────────────────────

    @Override
    public List<DebateResponse> getUpcomingDebates() {
        if (debatesCache != null && System.currentTimeMillis() - debatesCacheTime < CACHE_TTL) {
            return debatesCache;
        }
        debatesCache = fetchDebates();
        debatesCacheTime = System.currentTimeMillis();
        return debatesCache;
    }

    private List<DebateResponse> fetchDebates() {
        try {
            String today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
            String filter = "Datum ge " + today + "T00:00:00Z";
            String url = TK_BASE + "/Activiteit?$filter="
                    + URLEncoder.encode(filter, StandardCharsets.UTF_8)
                    + "&$orderby=" + URLEncoder.encode("Datum asc", StandardCharsets.UTF_8)
                    + "&$top=50&$format=json";

            JsonNode items = fetchJson(url).path("value");
            if (!items.isArray()) return List.of();

            List<DebateResponse> result = new ArrayList<>();
            for (JsonNode item : items) {
                String id    = textOf(item, "Id");
                String datum = textOf(item, "Datum");
                if (id == null || datum == null) continue;

                String date     = datum.contains("T") ? datum.substring(0, datum.indexOf('T')) : datum;
                String time     = parseTime(textOf(item, "Aanvangstijd"));
                String endTime  = parseTime(textOf(item, "Eindtijd"));
                String soort    = textOf(item, "Soort");
                String onderwerp = textOf(item, "Onderwerp");
                String locatie  = textOf(item, "Locatie") != null ? textOf(item, "Locatie") : textOf(item, "Zaal");
                String title    = onderwerp != null ? onderwerp : (soort != null ? soort : "Activiteit");

                result.add(new DebateResponse(id, title, date, time, endTime, locatie, mapType(soort), null));
            }

            result.sort(Comparator.comparing(DebateResponse::date)
                    .thenComparing(d -> d.time() != null ? d.time() : ""));
            return result;

        } catch (Exception e) {
            log.warn("Failed to fetch debates: {}", e.getMessage());
            return List.of();
        }
    }

    private String mapType(String soort) {
        if (soort == null) return "debat";
        String s = soort.toLowerCase();
        if (s.contains("plenair"))                      return "plenair";
        if (s.contains("commissie") || s.contains("wetgeving")) return "commissie";
        if (s.contains("vragenuur"))                    return "vragenuur";
        if (s.contains("stemming"))                     return "stemming";
        return "debat";
    }

    private String parseTime(String raw) {
        if (raw == null) return null;
        try {
            int tIdx = raw.indexOf('T');
            String timePart = tIdx >= 0 ? raw.substring(tIdx + 1) : raw;
            // strip timezone offset (+02:00 / -05:00 / Z)
            int plusIdx  = timePart.indexOf('+');
            int minusIdx = timePart.indexOf('-');
            int zIdx     = timePart.indexOf('Z');
            int cut = timePart.length();
            if (plusIdx  > 0) cut = Math.min(cut, plusIdx);
            if (minusIdx > 0) cut = Math.min(cut, minusIdx);
            if (zIdx     > 0) cut = Math.min(cut, zIdx);
            timePart = timePart.substring(0, cut);
            return LocalTime.parse(timePart.length() >= 8 ? timePart.substring(0, 8) : timePart)
                    .format(DateTimeFormatter.ofPattern("HH:mm"));
        } catch (Exception e) {
            return null;
        }
    }

    // ── Fracties ────────────────────────────────────────────────────────────────

    @Override
    public List<FractieResponse> getActiveFracties() {
        if (fractiesCache != null && !fractiesCache.isEmpty()
                && System.currentTimeMillis() - fractiesCacheTime < CACHE_TTL) {
            return fractiesCache;
        }
        fractiesCache = fetchFracties();
        fractiesCacheTime = System.currentTimeMillis();
        return fractiesCache;
    }

    private List<FractieResponse> fetchFracties() {
        try {
            String filter = "DatumInactief eq null and Verwijderd eq false";
            String url = TK_BASE + "/Fractie?$filter="
                    + URLEncoder.encode(filter, StandardCharsets.UTF_8)
                    + "&$top=100&$format=json";

            JsonNode items = fetchJson(url).path("value");
            if (!items.isArray()) return List.of();

            List<FractieResponse> result = new ArrayList<>();
            for (JsonNode item : items) {
                String afkorting = textOf(item, "Afkorting");
                int    zetels    = item.path("AantalZetels").asInt(0);
                if (afkorting == null || afkorting.isBlank() || zetels == 0) continue;

                Long stemmen = item.path("AantalStemmen").isNull()
                        ? null : item.path("AantalStemmen").longValue();
                result.add(new FractieResponse(afkorting, textOf(item, "NaamNL"), textOf(item, "NaamEN"), zetels, stemmen));
            }

            result.sort((a, b) -> Integer.compare(b.aantalZetels(), a.aantalZetels()));
            log.info("Loaded {} active fracties", result.size());
            return result;

        } catch (Exception e) {
            log.warn("Failed to fetch fracties: {}", e.getMessage());
            return List.of();
        }
    }

    // ── Person profiles ────────────────────────────────────────────────────────

    @Override
    public TkPersonProfileResponse getProfile(String firstName, String lastName) {
        if (firstName == null || lastName == null) return null;
        String key = (firstName + " " + lastName).toLowerCase();
        if (personCache.containsKey(key)) return personCache.get(key);

        TkPersonProfileResponse profile = fetchProfile(firstName, lastName);
        personCache.put(key, profile);
        return profile;
    }

    private TkPersonProfileResponse fetchProfile(String firstName, String lastName) {
        try {
            String filter = "Achternaam eq '" + lastName.replace("'", "''") + "' and Verwijderd eq false";
            String url = TK_BASE + "/Persoon?$filter="
                    + URLEncoder.encode(filter, StandardCharsets.UTF_8)
                    + "&$top=20&$format=json";

            JsonNode persons = fetchJson(url).path("value");
            if (!persons.isArray()) return null;

            JsonNode match = findPerson(persons, firstName);
            if (match == null) {
                log.debug("No TK person found for {} {}", firstName, lastName);
                return null;
            }

            String persoonId = textOf(match, "Id");
            return new TkPersonProfileResponse(
                    persoonId,
                    textOf(match, "Voornamen"),
                    textOf(match, "Achternaam"),
                    textOf(match, "Fractielabel"),
                    fetchCommittees(persoonId),
                    fetchNevenfuncties(persoonId)
            );
        } catch (Exception e) {
            log.debug("Failed to fetch TK profile for {} {}: {}", firstName, lastName, e.getMessage());
            return null;
        }
    }

    private JsonNode findPerson(JsonNode persons, String firstName) {
        String first = firstName.toLowerCase();
        for (JsonNode p : persons) {
            String roep = textOf(p, "Roepnaam");
            if (roep != null && roep.equalsIgnoreCase(first)) return p;
        }
        for (JsonNode p : persons) {
            String voor = textOf(p, "Voornamen");
            if (voor != null && voor.toLowerCase().contains(first)) return p;
        }
        return persons.size() == 1 ? persons.get(0) : null;
    }

    private List<TkNevenfunctieResponse> fetchNevenfuncties(String persoonId) {
        try {
            String filter = "Persoon_Id eq " + persoonId + " and Verwijderd eq false";
            String url = TK_BASE + "/PersoonNevenfunctie?$filter="
                    + URLEncoder.encode(filter, StandardCharsets.UTF_8)
                    + "&$orderby=Van desc&$top=20&$format=json";

            JsonNode items = fetchJson(url).path("value");
            List<TkNevenfunctieResponse> result = new ArrayList<>();
            if (!items.isArray()) return result;

            for (JsonNode item : items) {
                result.add(new TkNevenfunctieResponse(
                        textOf(item, "Functie"), textOf(item, "Werkgever"),
                        textOf(item, "VergoedingSoort"), textOf(item, "Van"), textOf(item, "TotEnMet")));
            }
            return result;
        } catch (Exception e) {
            return List.of();
        }
    }

    private List<TkCommitteeResponse> fetchCommittees(String persoonId) {
        try {
            String filter = "Persoon_Id eq " + persoonId + " and Verwijderd eq false";
            String url = TK_BASE + "/CommissieZetelVastPersoon?$filter="
                    + URLEncoder.encode(filter, StandardCharsets.UTF_8)
                    + "&$expand=CommissieZetel($expand=Commissie)"
                    + "&$top=30&$format=json";

            JsonNode items = fetchJson(url).path("value");
            List<TkCommitteeResponse> result = new ArrayList<>();
            if (!items.isArray()) return result;

            for (JsonNode item : items) {
                JsonNode commissie = item.path("CommissieZetel").path("Commissie");
                String naam = textOf(commissie, "NaamNL");
                if (naam == null) naam = textOf(commissie, "NaamWebNL");
                if (naam != null) {
                    result.add(new TkCommitteeResponse(naam, textOf(commissie, "Afkorting"), textOf(item, "Functie")));
                }
            }
            return result;
        } catch (Exception e) {
            return List.of();
        }
    }

    // ── Shared helpers ─────────────────────────────────────────────────────────

    private JsonNode fetchJson(String url) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .header("User-Agent", "ElectionsApp/1.0 (educational project)")
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new RuntimeException("TK API returned HTTP " + response.statusCode());
        }
        return objectMapper.readTree(response.body());
    }

    private String textOf(JsonNode node, String field) {
        JsonNode n = node.path(field);
        return n.isNull() || n.isMissingNode() ? null : n.asText(null);
    }
}
