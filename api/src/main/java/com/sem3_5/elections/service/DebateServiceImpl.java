package com.sem3_5.elections.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sem3_5.elections.dto.DebateResponse;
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
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Implementation of {@link DebateService} providing live debate data from the Tweede Kamer API.
 */
/**
 * Implementation of {@link DebateService} providing Debate business logic.
 */
@Service
public class DebateServiceImpl implements DebateService {

    private static final Logger log = LoggerFactory.getLogger(DebateServiceImpl.class);

    private static final String TK_API =
            "https://gegevensmagazijn.tweedekamer.nl/OData/v4/2.0/Activiteit";

    // Cache for 1 hour — debate schedule doesn't change by the minute
    private static final long CACHE_TTL_MS = 60 * 60 * 1000L;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final AtomicReference<List<DebateResponse>> cache = new AtomicReference<>(List.of());
    private final AtomicLong cacheTime = new AtomicLong(0);

    @Override
    public List<DebateResponse> getUpcomingDebates() {
        long now = System.currentTimeMillis();
        if (now - cacheTime.get() < CACHE_TTL_MS) {
            return cache.get();
        }

        List<DebateResponse> debates = fetchFromApi();
        cache.set(List.copyOf(debates));
        cacheTime.set(now);
        return cache.get();
    }

    private List<DebateResponse> fetchFromApi() {
        try {
            String today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);

            // Fetch upcoming activiteiten, ordered by date, limited to next 90 days
            String filter = "Datum ge " + today + "T00:00:00Z";
            String url = TK_API
                    + "?$filter=" + URLEncoder.encode(filter, StandardCharsets.UTF_8)
                    + "&$orderby=" + URLEncoder.encode("Datum asc", StandardCharsets.UTF_8)
                    + "&$top=50"
                    + "&$format=json";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("User-Agent", "ElectionsApp/1.0 (educational project)")
                    .header("Accept", "application/json")
                    .timeout(Duration.ofSeconds(15))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                log.warn("Tweede Kamer API returned HTTP {}", response.statusCode());
                return List.of();
            }

            return parseResponse(response.body());
        } catch (Exception e) {
            log.warn("Failed to fetch debates from Tweede Kamer API: {}", e.getMessage());
            return List.of();
        }
    }

    private List<DebateResponse> parseResponse(String json) {
        List<DebateResponse> result = new ArrayList<>();
        try {
            JsonNode root = objectMapper.readTree(json);
            JsonNode items = root.path("value");
            if (!items.isArray()) return List.of();

            for (JsonNode item : items) {
                String id        = textOf(item, "Id");
                String soort     = textOf(item, "Soort");
                String onderwerp = textOf(item, "Onderwerp");  // actual subject/title field
                String datum     = textOf(item, "Datum");      // ISO datetime with date
                String start     = textOf(item, "Aanvangstijd"); // full ISO datetime e.g. "2026-05-26T16:30:00+02:00"
                String eind      = textOf(item, "Eindtijd");     // full ISO datetime
                String locatie   = textOf(item, "Locatie");
                String zaal      = textOf(item, "Zaal");

                if (id == null || datum == null) continue;

                String date     = parseDate(datum);
                String time     = parseTimeFromIso(start);
                String endTime  = parseTimeFromIso(eind);
                String type     = mapType(soort);
                String title    = onderwerp != null ? onderwerp : (soort != null ? soort : "Activiteit");
                String location = locatie != null ? locatie : zaal;

                result.add(new DebateResponse(id, title, date, time, endTime, location, type, null));
            }

            result.sort(Comparator.comparing(DebateResponse::date)
                    .thenComparing(d -> d.time() != null ? d.time() : ""));
        } catch (Exception e) {
            log.warn("Failed to parse Tweede Kamer API response: {}", e.getMessage());
        }
        return result;
    }

    /** Maps the Dutch Soort string to a simple frontend type key. */
    private String mapType(String soort) {
        if (soort == null) return "debat";
        String s = soort.toLowerCase();
        if (s.contains("plenair"))     return "plenair";
        if (s.contains("commissie"))   return "commissie";
        if (s.contains("wetgeving"))   return "commissie";
        if (s.contains("vragenuur"))   return "vragenuur";
        if (s.contains("stemming"))    return "stemming";
        return "debat";
    }

    /** Extracts yyyy-MM-dd from an ISO datetime or plain date string. */
    private String parseDate(String raw) {
        if (raw == null) return null;
        // "2026-05-13T10:15:00+01:00" → "2026-05-13"
        int tIdx = raw.indexOf('T');
        return tIdx > 0 ? raw.substring(0, tIdx) : raw;
    }

    /**
     * Extracts HH:mm from a full ISO datetime like "2026-05-26T16:30:00+02:00"
     * or a plain time string like "16:30:00".
     */
    private String parseTimeFromIso(String raw) {
        if (raw == null) return null;
        try {
            // Handle full ISO datetime: take the part after 'T' and strip timezone offset
            int tIdx = raw.indexOf('T');
            String timePart = tIdx >= 0 ? raw.substring(tIdx + 1) : raw;
            // Strip timezone offset (+02:00 or -05:00 or Z)
            int plusIdx = timePart.indexOf('+');
            int minusIdx = timePart.indexOf('-');
            int zIdx = timePart.indexOf('Z');
            int cutAt = timePart.length();
            if (plusIdx > 0) cutAt = Math.min(cutAt, plusIdx);
            if (minusIdx > 0) cutAt = Math.min(cutAt, minusIdx);
            if (zIdx > 0)    cutAt = Math.min(cutAt, zIdx);
            timePart = timePart.substring(0, cutAt);  // e.g. "16:30:00"
            LocalTime t = LocalTime.parse(timePart.length() >= 8 ? timePart.substring(0, 8) : timePart);
            return t.format(DateTimeFormatter.ofPattern("HH:mm"));
        } catch (Exception e) {
            return null;
        }
    }

    private String textOf(JsonNode node, String field) {
        JsonNode n = node.path(field);
        return n.isNull() || n.isMissingNode() ? null : n.asText(null);
    }
}
