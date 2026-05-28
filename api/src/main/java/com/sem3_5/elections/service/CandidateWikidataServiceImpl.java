package com.sem3_5.elections.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sem3_5.elections.model.WikidataCandidateCache;
import com.sem3_5.elections.repository.WikidataCandidateCacheRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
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
 * Implementation of {@link CandidateWikidataService} providing Wikidata-enriched candidate information.
 */
/**
 * Implementation of {@link CandidateWikidataService} providing CandidateWikidata business logic.
 */
@Service
public class CandidateWikidataServiceImpl implements CandidateWikidataService {

    private static final Logger log = LoggerFactory.getLogger(CandidateWikidataServiceImpl.class);
    private static final String SEARCH_API   = "https://www.wikidata.org/w/api.php";
    private static final String SPARQL_ENDPOINT = "https://query.wikidata.org/sparql";
    private static final String WIKIPEDIA_API   = "https://nl.wikipedia.org/api/rest_v1/page/summary/";
    private static final String USER_AGENT = "ElectionsApp/1.0 (educational project)";

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private WikidataCandidateCacheRepository candidateCacheRepository;

    private final Map<String, WikidataCandidateInfo> cache = new ConcurrentHashMap<>();

    public WikidataCandidateInfo getCandidateInfo(String firstName, String lastName) {
        String fullName = (firstName + " " + lastName).trim();
        String key = fullName.toLowerCase();

        // In-memory cache (fast path within a single run)
        WikidataCandidateInfo cached = cache.get(key);
        if (cached != null) return cached;

        // DB cache (survives restarts)
        WikidataCandidateCache dbEntry = candidateCacheRepository.findById(key);
        if (dbEntry != null) {
            WikidataCandidateInfo info = dbEntry.toInfo();
            cache.put(key, info);
            return info;
        }

        // Not in DB — fetch from API (rate-limited), then persist
        WikidataCandidateInfo info = fetchInfo(fullName);
        candidateCacheRepository.save(WikidataCandidateCache.fromInfo(key, info));
        cache.put(key, info);
        return info;
    }

    private WikidataCandidateInfo fetchInfo(String fullName) {
        String entityId = searchEntityId(fullName);
        if (entityId == null) {
            log.debug("No Wikidata entity found for '{}'", fullName);
            return WikidataCandidateInfo.empty();
        }
        return fetchFromWikidata(fullName, entityId);
    }

    /**
     * Uses the Wikidata search API to resolve a name to an entity ID (e.g. "Q12345").
     */
    private String searchEntityId(String fullName) {
        sleep(1000); // rate-limit: 1 s before each search API call
        try {
            String url = SEARCH_API + "?action=wbsearchentities"
                    + "&search=" + URLEncoder.encode(fullName, StandardCharsets.UTF_8)
                    + "&language=nl&type=item&limit=5&format=json";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("User-Agent", USER_AGENT)
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                log.warn("Wikidata search returned HTTP {} for '{}'", response.statusCode(), fullName);
                return null;
            }

            JsonNode results = objectMapper.readTree(response.body()).path("search");
            for (JsonNode item : results) {
                String id = item.path("id").asText(null);
                if (id != null) return id;
            }
        } catch (Exception e) {
            log.warn("Wikidata entity search failed for '{}': {}", fullName, e.getMessage());
        }
        return null;
    }

    /**
     * Runs a targeted SPARQL query for a specific Wikidata entity ID.
     */
    private WikidataCandidateInfo fetchFromWikidata(String fullName, String entityId) {
        String sparql = buildQuery(entityId);
        sleep(1000); // rate-limit: 1 s before each SPARQL call
        try {
            String url = SPARQL_ENDPOINT + "?query=" + URLEncoder.encode(sparql, StandardCharsets.UTF_8) + "&format=json";
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Accept", "application/sparql-results+json")
                    .header("User-Agent", USER_AGENT)
                    .timeout(Duration.ofSeconds(15))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 429) {
                log.warn("Wikidata rate-limited (429) for '{}', retrying in 10 seconds…", fullName);
                sleep(10000);
                response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            }
            if (response.statusCode() != 200) {
                log.warn("Wikidata SPARQL returned HTTP {} for '{}'", response.statusCode(), fullName);
                return WikidataCandidateInfo.empty();
            }

            JsonNode bindings = objectMapper.readTree(response.body()).path("results").path("bindings");
            if (!bindings.isArray() || bindings.isEmpty()) {
                return WikidataCandidateInfo.empty();
            }

            String birthDate      = null;
            String birthPlace     = null;
            String nationality    = null;
            String party          = null;
            String partyStartYear = null;
            String imageUrl       = null;
            String wikipediaTitle = null;
            String twitterHandle  = null;
            String spouse         = null;
            String religion       = null;
            String ethnicity      = null;
            String height         = null;
            String nickname       = null;
            List<String> occupations   = new ArrayList<>();
            List<String> positionsHeld = new ArrayList<>();
            List<String> educatedAt    = new ArrayList<>();
            List<String> notableWorks  = new ArrayList<>();
            List<String> awards        = new ArrayList<>();
            List<String> languages     = new ArrayList<>();

            for (JsonNode row : bindings) {
                if (birthDate     == null) birthDate     = textOf(row, "birthDate");
                if (birthPlace    == null) birthPlace    = textOf(row, "birthPlaceLabel");
                if (nationality   == null) nationality   = textOf(row, "nationalityLabel");
                if (party         == null) party         = textOf(row, "partyLabel");
                if (imageUrl      == null) imageUrl      = textOf(row, "image");
                if (twitterHandle == null) twitterHandle = textOf(row, "twitter");
                if (spouse        == null) spouse        = textOf(row, "spouseLabel");
                if (religion      == null) religion      = textOf(row, "religionLabel");
                if (ethnicity     == null) ethnicity     = textOf(row, "ethnicityLabel");
                if (height        == null) height        = textOf(row, "height");
                if (nickname      == null) nickname      = textOf(row, "nickname");

                if (wikipediaTitle == null) {
                    String article = textOf(row, "article");
                    if (article != null) {
                        int slash = article.lastIndexOf('/');
                        wikipediaTitle = slash >= 0 ? article.substring(slash + 1) : article;
                    }
                }
                if (partyStartYear == null) {
                    String ms = textOf(row, "memberSince");
                    if (ms != null && ms.length() >= 4) partyStartYear = ms.substring(0, 4);
                }

                addIfNew(occupations,   textOf(row, "occupationLabel"));
                addIfNew(positionsHeld, textOf(row, "positionLabel"));
                addIfNew(educatedAt,    textOf(row, "educatedAtLabel"));
                addIfNew(notableWorks,  textOf(row, "notableWorkLabel"));
                addIfNew(awards,        textOf(row, "awardLabel"));
                addIfNew(languages,     textOf(row, "languageLabel"));
            }

            if (birthDate != null && birthDate.contains("T")) {
                birthDate = birthDate.substring(0, birthDate.indexOf('T'));
            }

            if (height != null && !height.isBlank()) {
                try {
                    double h = Double.parseDouble(height);
                    height = (h > 10) ? Math.round(h) + " cm" : String.format("%.2f m", h);
                } catch (NumberFormatException ignored) {}
            }

            sleep(500); // rate-limit before Wikipedia call
            String description = wikipediaTitle != null ? fetchWikipediaDescription(wikipediaTitle) : null;

            return new WikidataCandidateInfo(
                    description, birthDate, birthPlace, nationality,
                    party, partyStartYear, List.copyOf(occupations),
                    List.copyOf(positionsHeld), imageUrl, wikipediaTitle,
                    List.copyOf(educatedAt), twitterHandle, List.copyOf(notableWorks),
                    List.copyOf(awards), spouse, List.copyOf(languages),
                    religion, ethnicity, height, nickname
            );

        } catch (Exception e) {
            log.warn("Failed to fetch Wikidata info for candidate '{}': {}", fullName, e.getMessage());
            return WikidataCandidateInfo.empty();
        }
    }

    private String buildQuery(String entityId) {
        return """
                SELECT DISTINCT ?birthDate ?birthPlaceLabel ?nationalityLabel ?partyLabel ?memberSince
                  ?occupationLabel ?positionLabel ?image ?article
                  ?educatedAtLabel ?notableWorkLabel ?awardLabel ?languageLabel
                  ?twitter ?spouseLabel ?religionLabel ?ethnicityLabel ?height ?nickname
                WHERE {
                  BIND(wd:%s AS ?person)
                  OPTIONAL { ?person wdt:P569 ?birthDate. }
                  OPTIONAL { ?person wdt:P19 ?birthPlace. }
                  OPTIONAL { ?person wdt:P27 ?nationality. }
                  OPTIONAL {
                    ?person p:P102 ?partyStmt.
                    ?partyStmt ps:P102 ?partyEntity.
                    OPTIONAL { ?partyStmt pq:P580 ?memberSince. }
                    ?partyEntity rdfs:label ?partyLabel.
                    FILTER(LANG(?partyLabel) = "nl" || LANG(?partyLabel) = "en")
                  }
                  OPTIONAL { ?person wdt:P18 ?image. }
                  OPTIONAL { ?person wdt:P106 ?occupation. }
                  OPTIONAL { ?person wdt:P39 ?position. }
                  OPTIONAL { ?person wdt:P69 ?educatedAt. }
                  OPTIONAL { ?person wdt:P800 ?notableWork. }
                  OPTIONAL { ?person wdt:P166 ?award. }
                  OPTIONAL { ?person wdt:P1412 ?language. }
                  OPTIONAL { ?person wdt:P2002 ?twitter. }
                  OPTIONAL { ?person wdt:P26 ?spouse. }
                  OPTIONAL { ?person wdt:P140 ?religion. }
                  OPTIONAL { ?person wdt:P172 ?ethnicity. }
                  OPTIONAL { ?person wdt:P2048 ?height. }
                  OPTIONAL { ?person wdt:P1449 ?nickname. }
                  OPTIONAL {
                    ?article schema:about ?person;
                             schema:inLanguage "nl";
                             schema:isPartOf <https://nl.wikipedia.org/>.
                  }
                  SERVICE wikibase:label { bd:serviceParam wikibase:language "nl,en". }
                }
                LIMIT 50
                """.formatted(entityId);
    }

    private void addIfNew(List<String> list, String value) {
        if (value != null && !list.contains(value)) list.add(value);
    }

    private String fetchWikipediaDescription(String title) {
        try {
            String encodedTitle = URLEncoder.encode(title, StandardCharsets.UTF_8);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(WIKIPEDIA_API + encodedTitle))
                    .header("User-Agent", USER_AGENT)
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                return objectMapper.readTree(response.body()).path("extract").asText(null);
            }
        } catch (Exception e) {
            log.debug("Failed to fetch Wikipedia description for {}: {}", title, e.getMessage());
        }
        return null;
    }

    private String textOf(JsonNode row, String field) {
        JsonNode node = row.path(field).path("value");
        return node.isMissingNode() ? null : node.asText(null);
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
