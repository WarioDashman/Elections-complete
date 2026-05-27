package com.sem3_5.elections.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sem3_5.elections.dto.FractieResponse;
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
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Fetches the live list of active fracties (party groups) from the Tweede Kamer
 * OData API, including their current seat counts.
 */
/**
 * Implementation of {@link FractieService} providing Fractie business logic.
 */
@Service
public class FractieServiceImpl implements FractieService {

    private static final Logger log = LoggerFactory.getLogger(FractieServiceImpl.class);
    private static final String TK_API = "https://gegevensmagazijn.tweedekamer.nl/OData/v4/2.0/Fractie";
    private static final long CACHE_TTL_MS = 60 * 60 * 1000L; // 1 h

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final AtomicReference<List<FractieResponse>> cache = new AtomicReference<>(List.of());
    private final AtomicLong cacheTime = new AtomicLong(0);

    public List<FractieResponse> getActiveFracties() {
        long now = System.currentTimeMillis();
        if (now - cacheTime.get() < CACHE_TTL_MS && !cache.get().isEmpty()) {
            return cache.get();
        }
        List<FractieResponse> result = fetchFromApi();
        cache.set(List.copyOf(result));
        cacheTime.set(now);
        return cache.get();
    }

    private List<FractieResponse> fetchFromApi() {
        try {
            String filter = "DatumInactief eq null and Verwijderd eq false";
            String url = TK_API
                    + "?$filter=" + URLEncoder.encode(filter, StandardCharsets.UTF_8)
                    + "&$top=100"
                    + "&$format=json";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Accept", "application/json")
                    .header("User-Agent", "ElectionsApp/1.0 (educational project)")
                    .timeout(Duration.ofSeconds(15))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                log.warn("Tweede Kamer Fractie API returned HTTP {}", response.statusCode());
                return List.of();
            }
            return parseResponse(response.body());
        } catch (Exception e) {
            log.warn("Failed to fetch fracties: {}", e.getMessage());
            return List.of();
        }
    }

    private List<FractieResponse> parseResponse(String json) {
        List<FractieResponse> result = new ArrayList<>();
        try {
            JsonNode items = objectMapper.readTree(json).path("value");
            if (!items.isArray()) return List.of();

            for (JsonNode item : items) {
                String afkorting = textOf(item, "Afkorting");
                String naamNL    = textOf(item, "NaamNL");
                String naamEN    = textOf(item, "NaamEN");
                int    zetels    = item.path("AantalZetels").asInt(0);
                Long   stemmen   = item.path("AantalStemmen").isNull()
                        ? null : item.path("AantalStemmen").longValue();

                // Skip placeholder records (no abbreviation or zero seats)
                if (afkorting == null || afkorting.isBlank() || zetels == 0) continue;

                result.add(new FractieResponse(afkorting, naamNL, naamEN, zetels, stemmen));
            }
            result.sort((a, b) -> Integer.compare(b.aantalZetels(), a.aantalZetels()));
            log.info("Loaded {} active fracties from Tweede Kamer API", result.size());
        } catch (Exception e) {
            log.warn("Failed to parse fracties response: {}", e.getMessage());
        }
        return result;
    }

    private String textOf(JsonNode node, String field) {
        JsonNode n = node.path(field);
        return n.isNull() || n.isMissingNode() ? null : n.asText(null);
    }
}
