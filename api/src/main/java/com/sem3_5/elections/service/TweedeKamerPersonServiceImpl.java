package com.sem3_5.elections.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Looks up a Tweede Kamer MP profile by name and returns their
 * committee memberships and side positions (nevenfuncties).
 */
/**
 * Implementation of {@link TweedeKamerPersonService} providing TweedeKamerPerson business logic.
 */
@Service
public class TweedeKamerPersonServiceImpl implements TweedeKamerPersonService {

    private static final Logger log = LoggerFactory.getLogger(TweedeKamerPersonServiceImpl.class);
    private static final String TK_BASE = "https://gegevensmagazijn.tweedekamer.nl/OData/v4/2.0";

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Cache by "firstName lastName" key — MP data rarely changes
    private final Map<String, TkPersonProfileResponse> cache = new ConcurrentHashMap<>();

    public TkPersonProfileResponse getProfile(String firstName, String lastName) {
        if (firstName == null || lastName == null) return null;
        String key = (firstName + " " + lastName).toLowerCase();
        return cache.computeIfAbsent(key, k -> fetchProfile(firstName, lastName));
    }

    private TkPersonProfileResponse fetchProfile(String firstName, String lastName) {
        try {
            // 1. Find person by last name, then match first name
            String filter = "Achternaam eq '" + lastName.replace("'", "''") + "' and Verwijderd eq false";
            String personUrl = TK_BASE + "/Persoon?$filter="
                    + URLEncoder.encode(filter, StandardCharsets.UTF_8)
                    + "&$top=20&$format=json";

            JsonNode persons = fetch(personUrl).path("value");
            if (!persons.isArray()) return null;

            JsonNode match = findPerson(persons, firstName);
            if (match == null) {
                log.debug("No TK person found for {} {}", firstName, lastName);
                return null;
            }

            String persoonId   = textOf(match, "Id");
            String voornamen   = textOf(match, "Voornamen");
            String achternaam  = textOf(match, "Achternaam");
            String fractielabel = textOf(match, "Fractielabel");

            // 2. Fetch nevenfuncties (side positions)
            List<TkNevenfunctieResponse> nevenfuncties = fetchNevenfuncties(persoonId);

            // 3. Fetch committee memberships
            List<TkCommitteeResponse> committees = fetchCommittees(persoonId);

            return new TkPersonProfileResponse(persoonId, voornamen, achternaam, fractielabel, committees, nevenfuncties);
        } catch (Exception e) {
            log.debug("Failed to fetch TK profile for {} {}: {}", firstName, lastName, e.getMessage());
            return null;
        }
    }

    private JsonNode findPerson(JsonNode persons, String firstName) {
        String first = firstName.toLowerCase();
        // Prefer exact roepnaam match, fall back to voornamen contains
        for (JsonNode p : persons) {
            String roep = textOf(p, "Roepnaam");
            if (roep != null && roep.equalsIgnoreCase(first)) return p;
        }
        for (JsonNode p : persons) {
            String voor = textOf(p, "Voornamen");
            if (voor != null && voor.toLowerCase().contains(first)) return p;
        }
        // Fall back: return first result if there's exactly one
        return persons.size() == 1 ? persons.get(0) : null;
    }

    private List<TkNevenfunctieResponse> fetchNevenfuncties(String persoonId) {
        try {
            String filter = "Persoon_Id eq " + persoonId + " and Verwijderd eq false";
            String url = TK_BASE + "/PersoonNevenfunctie?$filter="
                    + URLEncoder.encode(filter, StandardCharsets.UTF_8)
                    + "&$orderby=Van desc&$top=20&$format=json";

            JsonNode items = fetch(url).path("value");
            List<TkNevenfunctieResponse> result = new ArrayList<>();
            if (!items.isArray()) return result;

            for (JsonNode item : items) {
                result.add(new TkNevenfunctieResponse(
                        textOf(item, "Functie"),
                        textOf(item, "Werkgever"),
                        textOf(item, "VergoedingSoort"),
                        textOf(item, "Van"),
                        textOf(item, "TotEnMet")
                ));
            }
            return result;
        } catch (Exception e) {
            log.debug("Failed to fetch nevenfuncties for {}: {}", persoonId, e.getMessage());
            return List.of();
        }
    }

    private List<TkCommitteeResponse> fetchCommittees(String persoonId) {
        try {
            // CommissieZetelVastPersoon links a person to a CommissieZetel (→ Commissie)
            String filter = "Persoon_Id eq " + persoonId + " and Verwijderd eq false";
            String url = TK_BASE + "/CommissieZetelVastPersoon?$filter="
                    + URLEncoder.encode(filter, StandardCharsets.UTF_8)
                    + "&$expand=CommissieZetel($expand=Commissie)"
                    + "&$top=30&$format=json";

            JsonNode items = fetch(url).path("value");
            List<TkCommitteeResponse> result = new ArrayList<>();
            if (!items.isArray()) return result;

            for (JsonNode item : items) {
                String functie = textOf(item, "Functie");
                JsonNode zetel    = item.path("CommissieZetel");
                JsonNode commissie = zetel.path("Commissie");

                String naam = textOf(commissie, "NaamNL");
                if (naam == null) naam = textOf(commissie, "NaamWebNL");
                String afk = textOf(commissie, "Afkorting");

                if (naam != null) {
                    result.add(new TkCommitteeResponse(naam, afk, functie));
                }
            }
            return result;
        } catch (Exception e) {
            log.debug("Failed to fetch committees for {}: {}", persoonId, e.getMessage());
            return List.of();
        }
    }

    private JsonNode fetch(String url) throws Exception {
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
