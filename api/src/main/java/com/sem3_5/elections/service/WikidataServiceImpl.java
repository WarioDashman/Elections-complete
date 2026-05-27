package com.sem3_5.elections.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sem3_5.elections.model.WikidataPartyCache;
import com.sem3_5.elections.repository.WikidataPartyCacheRepository;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementation of {@link WikidataService} providing Wikidata-enriched party information.
 */
/**
 * Implementation of {@link WikidataService} providing Wikidata business logic.
 */
@Service
public class WikidataServiceImpl implements WikidataService {

    private static final Logger log = LoggerFactory.getLogger(WikidataServiceImpl.class);
    private static final String SPARQL_ENDPOINT = "https://query.wikidata.org/sparql";
    private static final String WIKIPEDIA_API = "https://nl.wikipedia.org/api/rest_v1/page/summary/";

    private static final String SPARQL_QUERY = """
            SELECT DISTINCT ?partyLabel ?shortName
              (COALESCE(?logoImg, ?img) AS ?logo)
              ?website ?ideologyLabel ?positionLabel ?inception ?leaderLabel ?hqLabel ?article
            WHERE {
              {
                SELECT DISTINCT ?party WHERE {
                  ?party wdt:P31 wd:Q7278;
                         wdt:P17 wd:Q55.
                  MINUS { ?party wdt:P576 []. }
                }
              }
              OPTIONAL { ?party wdt:P1813 ?shortName. FILTER(LANG(?shortName) = "nl" || LANG(?shortName) = "" || LANG(?shortName) = "mul") }
              OPTIONAL { ?party wdt:P154 ?logoImg. }
              OPTIONAL { ?party wdt:P18 ?img. }
              OPTIONAL { ?party wdt:P856 ?website. }
              OPTIONAL { ?party wdt:P1142 ?ideology. }
              OPTIONAL { ?party wdt:P1387 ?position. }
              OPTIONAL { ?party wdt:P571 ?inception. }
              OPTIONAL { ?party wdt:P488 ?leader. }
              OPTIONAL { ?party wdt:P159 ?hq. }
              OPTIONAL {
                ?article schema:about ?party;
                         schema:inLanguage "nl";
                         schema:isPartOf <https://nl.wikipedia.org/>.
              }
              SERVICE wikibase:label { bd:serviceParam wikibase:language "nl,en". }
            }
            """;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(20))
            .build();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private WikidataPartyCacheRepository partyCacheRepository;

    private final Map<String, WikidataPartyInfo> cache = new ConcurrentHashMap<>();
    private volatile boolean loaded = false;
    private Map<String, WikidataPartyInfo> wikidataIndex = new HashMap<>();

    // Maps XML RegisteredName values (lowercase) to one or more Wikidata index keys to try.
    // Needed when the XML name format doesn't substring-match the Wikidata label.
    private static final Map<String, List<String>> XML_TO_WIKIDATA_KEYS = Map.of(
        "groenlinks / partij van de arbeid (pvda)", List.of("groenlinks-pvda", "groenlinks"),
        "bvnl / groep van haga",                   List.of("bvnl", "belang van nederland"),
        "pvv (partij voor de vrijheid)",            List.of("pvv", "partij voor de vrijheid"),
        "sp (socialistische partij)",               List.of("sp", "socialistische partij"),
        "staatkundig gereformeerde partij (sgp)",   List.of("staatkundig gereformeerde partij", "sgp"),
        "50plus",                                   List.of("50plus"),
        "bij1",                                     List.of("bij1"),
        "ja21",                                     List.of("ja21")
    );

    public WikidataPartyInfo getPartyInfo(String partyName) {
        ensureLoaded();

        // Return from in-memory cache if fully enriched (or has no wikipedia title to fetch)
        WikidataPartyInfo cached = cache.get(partyName);
        if (cached != null) {
            boolean needsWikipedia = cached.wikipediaTitle() != null
                    && cached.description() == null
                    && cached.historyText() == null;
            if (!needsWikipedia) return cached;
        }

        WikidataPartyInfo info = cache.computeIfAbsent(partyName, this::resolve);

        // Lazily fetch Wikipedia content if not yet enriched
        if (info.wikipediaTitle() != null && info.description() == null && info.historyText() == null) {
            String key = partyName.toLowerCase();
            WikidataPartyCache dbEntry = partyCacheRepository.findById(key);

            if (dbEntry != null && dbEntry.isWikipediaFetched()) {
                // Already fetched previously — use persisted result (may be null if page not found)
                info = withWikipediaContent(info, dbEntry.getDescription(), dbEntry.getHistoryText(), dbEntry.getWikipediaUrl());
            } else {
                // Fetch from Wikipedia with rate-limiting delays
                sleep(500);
                String description = fetchWikipediaDescription(info.wikipediaTitle());
                sleep(500);
                String historyText = fetchWikipediaHistory(info.wikipediaTitle());
                String wikipediaUrl = "https://nl.wikipedia.org/wiki/" + info.wikipediaTitle();
                info = withWikipediaContent(info, description, historyText, wikipediaUrl);

                // Persist enriched data
                if (dbEntry != null) {
                    dbEntry.setDescription(description);
                    dbEntry.setHistoryText(historyText);
                    dbEntry.setWikipediaUrl(wikipediaUrl);
                    dbEntry.setWikipediaFetched(true);
                    partyCacheRepository.save(dbEntry);
                } else {
                    partyCacheRepository.save(WikidataPartyCache.fromInfo(key, info, true));
                }
            }
            cache.put(partyName, info);
        }

        return info;
    }

    private synchronized void ensureLoaded() {
        if (loaded) return;
        try {
            // Load from DB if data is already cached there
            if (partyCacheRepository.existsByWikidataFetchedTrue()) {
                Map<String, WikidataPartyInfo> index = new HashMap<>();
                for (WikidataPartyCache entry : partyCacheRepository.findAll()) {
                    index.put(entry.getNameKey(), entry.toInfo());
                }
                wikidataIndex = index;
                log.info("Loaded {} Wikidata party index entries from database cache", index.size());
                return;
            }

            // DB is empty — fetch from Wikidata SPARQL
            log.info("Wikidata party cache is empty, fetching from SPARQL endpoint…");
            String url = SPARQL_ENDPOINT + "?query=" + URLEncoder.encode(SPARQL_QUERY, StandardCharsets.UTF_8) + "&format=json";
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Accept", "application/sparql-results+json")
                    .header("User-Agent", "ElectionsApp/1.0 (educational project)")
                    .timeout(Duration.ofSeconds(45))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 429) {
                log.warn("Wikidata rate-limited (429), retrying in 5 seconds…");
                sleep(5000);
                response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            }
            if (response.statusCode() != 200) {
                log.warn("Wikidata SPARQL returned HTTP {}: {}", response.statusCode(), response.body());
                return;
            }

            JsonNode bindings = objectMapper.readTree(response.body()).path("results").path("bindings");
            Map<String, WikidataPartyInfo> index = new HashMap<>();

            for (JsonNode row : bindings) {
                String label     = textOf(row, "partyLabel");
                String shortName = textOf(row, "shortName");
                String logo      = textOf(row, "logo");
                String website   = textOf(row, "website");
                String ideology  = textOf(row, "ideologyLabel");
                String position  = textOf(row, "positionLabel");
                String inception = textOf(row, "inception");
                String leader    = textOf(row, "leaderLabel");
                String hq        = textOf(row, "hqLabel");
                String article   = textOf(row, "article");

                Integer foundingYear = parseYear(inception);
                String wikipediaTitle = parseWikipediaTitle(article);
                List<String> ideologies = ideology != null ? List.of(ideology) : List.of();

                WikidataPartyInfo info = new WikidataPartyInfo(
                        logo, website, null, ideologies, position, foundingYear, leader, hq, wikipediaTitle, null, null);

                if (label != null) {
                    index.merge(label.toLowerCase(), info, WikidataServiceImpl::mergeInfo);
                }
                if (shortName != null) {
                    WikidataPartyInfo base = label != null ? index.get(label.toLowerCase()) : WikidataPartyInfo.empty();
                    index.merge(shortName.toLowerCase(), base, WikidataServiceImpl::mergeInfo);
                }
            }

            wikidataIndex = index;
            log.info("Loaded {} Wikidata index entries for Dutch parties from SPARQL", index.size());

            // Persist all index entries to DB so future restarts skip the SPARQL call
            List<WikidataPartyCache> toSave = new ArrayList<>();
            for (Map.Entry<String, WikidataPartyInfo> e : index.entrySet()) {
                toSave.add(WikidataPartyCache.fromInfo(e.getKey(), e.getValue(), false));
            }
            partyCacheRepository.saveAll(toSave);
            log.info("Saved {} Wikidata party entries to database cache", toSave.size());

        } catch (Exception e) {
            log.warn("Failed to load Wikidata party data: {}", e.getMessage());
        } finally {
            loaded = true;
        }
    }

    private WikidataPartyInfo resolve(String partyName) {
        String key = partyName.toLowerCase();

        // 1. Exact match
        WikidataPartyInfo hit = wikidataIndex.get(key);
        if (hit != null) return hit;

        // 2. Known XML name → explicit Wikidata key mappings
        List<String> candidates = XML_TO_WIKIDATA_KEYS.get(key);
        if (candidates != null) {
            for (String candidate : candidates) {
                WikidataPartyInfo mapped = wikidataIndex.get(candidate);
                if (mapped != null) return mapped;
            }
        }

        // 3. Substring match: XML name contains a Wikidata key
        for (Map.Entry<String, WikidataPartyInfo> entry : wikidataIndex.entrySet()) {
            if (key.contains(entry.getKey())) return entry.getValue();
        }

        // 4. Substring match: Wikidata key contains the XML name
        for (Map.Entry<String, WikidataPartyInfo> entry : wikidataIndex.entrySet()) {
            if (entry.getKey().contains(key)) return entry.getValue();
        }

        log.debug("No Wikidata match found for '{}'", partyName);
        return WikidataPartyInfo.empty();
    }

    private String fetchWikipediaDescription(String title) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(WIKIPEDIA_API + title))
                    .header("User-Agent", "ElectionsApp/1.0 (educational project)")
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

    private String fetchWikipediaHistory(String title) {
        try {
            String url = "https://nl.wikipedia.org/w/api.php?action=query&titles="
                    + URLEncoder.encode(title, StandardCharsets.UTF_8)
                    + "&prop=extracts&explaintext=true&format=json";
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("User-Agent", "ElectionsApp/1.0 (educational project)")
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) return null;

            JsonNode pages = objectMapper.readTree(response.body()).path("query").path("pages");
            String fullText = pages.path(pages.fieldNames().next()).path("extract").asText(null);
            if (fullText == null || fullText.isBlank()) return null;

            String[] parts = fullText.split("(?m)^(?===)");
            for (String part : parts) {
                String firstLine = part.split("\n")[0]
                        .replaceAll("=", "").trim().toLowerCase();
                if (firstLine.matches("geschiedenis|oprichting|achtergrond|history")) {
                    String text = part.substring(part.indexOf('\n') + 1)
                            .replaceAll("(?m)^==+[^=\n]+==+\\s*\\n?", "")
                            .trim();
                    return text.length() > 1500 ? text.substring(0, 1500).trim() + "…" : text;
                }
            }
        } catch (Exception e) {
            log.debug("Failed to fetch Wikipedia history for {}: {}", title, e.getMessage());
        }
        return null;
    }

    private static WikidataPartyInfo mergeInfo(WikidataPartyInfo a, WikidataPartyInfo b) {
        List<String> merged = new ArrayList<>(a.ideologies());
        b.ideologies().forEach(i -> { if (!merged.contains(i)) merged.add(i); });
        return new WikidataPartyInfo(
                a.logoUrl()           != null ? a.logoUrl()           : b.logoUrl(),
                a.websiteUrl()        != null ? a.websiteUrl()        : b.websiteUrl(),
                a.description()       != null ? a.description()       : b.description(),
                List.copyOf(merged),
                a.politicalPosition() != null ? a.politicalPosition() : b.politicalPosition(),
                a.foundingYear()      != null ? a.foundingYear()      : b.foundingYear(),
                a.leader()            != null ? a.leader()            : b.leader(),
                a.headquarters()      != null ? a.headquarters()      : b.headquarters(),
                a.wikipediaTitle()    != null ? a.wikipediaTitle()    : b.wikipediaTitle(),
                a.historyText()       != null ? a.historyText()       : b.historyText(),
                a.wikipediaUrl()      != null ? a.wikipediaUrl()      : b.wikipediaUrl()
        );
    }

    private static WikidataPartyInfo withWikipediaContent(
            WikidataPartyInfo info, String description, String historyText, String wikipediaUrl) {
        return new WikidataPartyInfo(
                info.logoUrl(), info.websiteUrl(), description,
                info.ideologies(), info.politicalPosition(), info.foundingYear(),
                info.leader(), info.headquarters(), info.wikipediaTitle(),
                historyText, wikipediaUrl
        );
    }

    private static Integer parseYear(String inception) {
        if (inception == null || inception.length() < 4) return null;
        try { return Integer.parseInt(inception.substring(0, 4)); } catch (NumberFormatException e) { return null; }
    }

    private static String parseWikipediaTitle(String articleUrl) {
        if (articleUrl == null) return null;
        int slash = articleUrl.lastIndexOf('/');
        return slash >= 0 ? articleUrl.substring(slash + 1) : null;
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
