package com.sem3_5.elections.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class WikidataService {

    private static final Logger log = LoggerFactory.getLogger(WikidataService.class);
    private static final String SPARQL_ENDPOINT = "https://query.wikidata.org/sparql";

    // Fetches full label, short name (P1813), logo, website and Dutch description for all Dutch political parties.
    private static final String SPARQL_QUERY = """
            SELECT DISTINCT ?partyLabel ?shortName (COALESCE(?logoImg, ?img) AS ?logo) ?website ?description WHERE {
              ?party wdt:P31 wd:Q7278;
                     wdt:P17 wd:Q55.
              OPTIONAL { ?party wdt:P1813 ?shortName. FILTER(LANG(?shortName) = "nl" || LANG(?shortName) = "") }
              OPTIONAL { ?party wdt:P154 ?logoImg. }
              OPTIONAL { ?party wdt:P18 ?img. }
              OPTIONAL { ?party wdt:P856 ?website. }
              OPTIONAL {
                ?party schema:description ?description.
                FILTER(LANG(?description) = "nl")
              }
              SERVICE wikibase:label { bd:serviceParam wikibase:language "nl,en". }
            }
            """;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final Map<String, WikidataPartyInfo> cache = new ConcurrentHashMap<>();
    private volatile boolean loaded = false;
    // Indexed by both full label (lowercase) and short name (lowercase) → same info object
    private Map<String, WikidataPartyInfo> wikidataIndex = new HashMap<>();

    public WikidataPartyInfo getPartyInfo(String partyName) {
        ensureLoaded();
        return cache.computeIfAbsent(partyName, this::resolve);
    }

    private synchronized void ensureLoaded() {
        if (loaded) return;
        try {
            String url = SPARQL_ENDPOINT + "?query=" + URLEncoder.encode(SPARQL_QUERY, StandardCharsets.UTF_8) + "&format=json";
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Accept", "application/sparql-results+json")
                    .header("User-Agent", "ElectionsApp/1.0 (educational project)")
                    .timeout(Duration.ofSeconds(20))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                log.warn("Wikidata SPARQL returned HTTP {}: {}", response.statusCode(), response.body());
                return;
            }

            JsonNode bindings = objectMapper.readTree(response.body()).path("results").path("bindings");
            Map<String, WikidataPartyInfo> index = new HashMap<>();

            for (JsonNode row : bindings) {
                String label = textOf(row, "partyLabel");
                String shortName = textOf(row, "shortName");
                String logo = textOf(row, "logo");
                String website = textOf(row, "website");
                String description = textOf(row, "description");

                if (label != null) {
                    index.merge(label.toLowerCase(), new WikidataPartyInfo(logo, website, description), WikidataService::mergeInfo);
                }
                if (shortName != null) {
                    String shortKey = shortName.toLowerCase();
                    // Point the short name at the same merged entry as the label
                    WikidataPartyInfo base = label != null ? index.get(label.toLowerCase()) : WikidataPartyInfo.empty();
                    index.merge(shortKey, base, WikidataService::mergeInfo);
                }
            }

            wikidataIndex = index;
            log.info("Loaded {} Wikidata index entries for Dutch parties", index.size());
        } catch (Exception e) {
            log.warn("Failed to load Wikidata party data: {}", e.getMessage());
        } finally {
            loaded = true;
        }
    }

    private WikidataPartyInfo resolve(String partyName) {
        String key = partyName.toLowerCase();

        // 1. Exact match on full name or short name
        WikidataPartyInfo hit = wikidataIndex.get(key);
        if (hit != null) {
            log.debug("Wikidata exact match for '{}'", partyName);
            return hit;
        }

        // 2. Substring: our name contains the Wikidata key (e.g. "PVV (Partij voor de Vrijheid)" contains "pvv")
        for (Map.Entry<String, WikidataPartyInfo> entry : wikidataIndex.entrySet()) {
            if (key.contains(entry.getKey())) {
                log.debug("Wikidata substring match for '{}' via '{}'", partyName, entry.getKey());
                return entry.getValue();
            }
        }

        // 3. Reverse: Wikidata key contains our name (e.g. "groenlinks" contains "groen")
        for (Map.Entry<String, WikidataPartyInfo> entry : wikidataIndex.entrySet()) {
            if (entry.getKey().contains(key)) {
                log.debug("Wikidata reverse match for '{}' via '{}'", partyName, entry.getKey());
                return entry.getValue();
            }
        }

        log.debug("No Wikidata match found for '{}'", partyName);
        return WikidataPartyInfo.empty();
    }

    private static WikidataPartyInfo mergeInfo(WikidataPartyInfo a, WikidataPartyInfo b) {
        return new WikidataPartyInfo(
                a.logoUrl() != null ? a.logoUrl() : b.logoUrl(),
                a.websiteUrl() != null ? a.websiteUrl() : b.websiteUrl(),
                a.description() != null ? a.description() : b.description()
        );
    }

    private String textOf(JsonNode row, String field) {
        JsonNode node = row.path(field).path("value");
        return node.isMissingNode() ? null : node.asText(null);
    }
}
