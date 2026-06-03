package com.sem3_5.elections.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sem3_5.elections.model.WikidataCandidateCache;
import com.sem3_5.elections.model.WikidataPartyCache;
import com.sem3_5.elections.repository.WikidataCandidateCacheRepository;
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

/**
 * Implementation of {@link WikidataService}.
 *
 * <p>Handles both party and candidate lookups against the Wikidata SPARQL endpoint
 * and Wikipedia REST API. A two-level cache is used for each type:
 * <ol>
 *   <li>In-memory {@link ConcurrentHashMap} — fast path within a single JVM run.</li>
 *   <li>Database table — survives application restarts.</li>
 * </ol>
 * All external HTTP calls are rate-limited with short sleeps to respect
 * Wikidata's fair-use policy.</p>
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

    @Autowired
    private WikidataCandidateCacheRepository candidateCacheRepository;

    // ── Party cache ────────────────────────────────────────────────────────────
    private final Map<String, WikidataPartyInfo> cache = new HashMap<>();
    private boolean loaded = false;
    private Map<String, WikidataPartyInfo> wikidataIndex = new HashMap<>();

    // Maps XML RegisteredName values (lowercase) to one or more Wikidata index keys to try.
    // Needed when the XML name format doesn't substring-match the Wikidata label.
    private static final Map<String, List<String>> XML_TO_WIKIDATA_KEYS;
    static {
        Map<String, List<String>> m = new HashMap<>();
        // ── TK2023 / TK2025 ───────────────────────────────────────────────────
        m.put("groenlinks / partij van de arbeid (pvda)", List.of("groenlinks-pvda", "groenlinks"));
        m.put("bvnl / groep van haga",                    List.of("bvnl", "belang van nederland"));
        m.put("pvv (partij voor de vrijheid)",             List.of("pvv", "partij voor de vrijheid"));
        m.put("sp (socialistische partij)",                List.of("sp", "socialistische partij"));
        m.put("staatkundig gereformeerde partij (sgp)",    List.of("staatkundig gereformeerde partij", "sgp"));
        m.put("nieuw sociaal contract (nsc)",              List.of("nieuw sociaal contract", "nsc"));
        m.put("50plus",                                    List.of("50plus"));
        m.put("bij1",                                      List.of("bij1"));
        m.put("ja21",                                      List.of("ja21"));
        // ── TK2017 / TK2021 (full official names with abbreviation suffix) ────
        m.put("partij van de arbeid (p.v.d.a.)",           List.of("partij van de arbeid", "pvda"));
        m.put("democraten 66 (d66)",                       List.of("d66", "democraten 66"));
        // ── TK2025 ────────────────────────────────────────────────────────────
        m.put("belang van nederland (bvnl)",               List.of("bvnl", "belang van nederland"));
        // ── All years ─────────────────────────────────────────────────────────
        m.put("lp (libertaire partij)",                    List.of("libertaire partij"));
        m.put("libertarische partij (lp)",                 List.of("libertaire partij")); // TK2017 spelling variant
        m.put("50 plus",                                   List.of("50plus"));             // TK2017 spacing variant
        XML_TO_WIKIDATA_KEYS = java.util.Collections.unmodifiableMap(m);
    }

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

    private void ensureLoaded() {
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
                    .header("User-Agent", USER_AGENT)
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

    private String fetchWikipediaHistory(String title) {
        try {
            String url = "https://nl.wikipedia.org/w/api.php?action=query&titles="
                    + URLEncoder.encode(title, StandardCharsets.UTF_8)
                    + "&prop=extracts&explaintext=true&format=json";
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("User-Agent", USER_AGENT)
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

    // ── Candidate lookup ───────────────────────────────────────────────────────

    private static final String SEARCH_API = "https://www.wikidata.org/w/api.php";
    private static final String USER_AGENT = "Democratie/1.0 (school project)";

    /** In-memory candidate cache — fast path within a single JVM run. */
    private final Map<String, WikidataCandidateInfo> candidateCache = new HashMap<>();

    @Override
    public WikidataCandidateInfo getCandidateInfo(String firstName, String lastName) {
        String fullName = (firstName + " " + lastName).trim();
        String key = fullName.toLowerCase();

        WikidataCandidateInfo cached = candidateCache.get(key);
        if (cached != null) return cached;

        WikidataCandidateCache dbEntry = candidateCacheRepository.findById(key);
        if (dbEntry != null) {
            WikidataCandidateInfo info = dbEntry.toInfo();
            candidateCache.put(key, info);
            return info;
        }

        WikidataCandidateInfo info = fetchCandidateInfo(fullName);
        candidateCacheRepository.save(WikidataCandidateCache.fromInfo(key, info));
        candidateCache.put(key, info);
        return info;
    }

    /** Resolves a candidate name to a Wikidata entity ID and fetches enriched data. */
    private WikidataCandidateInfo fetchCandidateInfo(String fullName) {
        String entityId = searchCandidateEntityId(fullName);
        if (entityId == null) {
            log.debug("No Wikidata entity found for candidate '{}'", fullName);
            return WikidataCandidateInfo.empty();
        }
        return fetchCandidateFromWikidata(fullName, entityId);
    }

    /**
     * Uses the Wikidata search API to resolve a candidate name to an entity ID (e.g. "Q12345").
     *
     * @param fullName the candidate's full name
     * @return the Wikidata entity ID, or {@code null} when no result is found
     */
    private String searchCandidateEntityId(String fullName) {
        sleep(1000);
        try {
            String url = SEARCH_API + "?action=wbsearchentities"
                    + "&search=" + URLEncoder.encode(fullName, StandardCharsets.UTF_8)
                    + "&language=nl&type=item&limit=5&format=json";
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("User-Agent", USER_AGENT)
                    .timeout(Duration.ofSeconds(10))
                    .GET().build();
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
     * Runs a targeted SPARQL query for the given Wikidata entity ID and maps
     * the result to a {@link WikidataCandidateInfo}.
     *
     * @param fullName the candidate's full name (used only for logging)
     * @param entityId the Wikidata entity ID to query
     * @return enriched candidate info, or an empty object on failure
     */
    private WikidataCandidateInfo fetchCandidateFromWikidata(String fullName, String entityId) {
        String sparql = buildCandidateQuery(entityId);
        sleep(1000);
        try {
            String url = SPARQL_ENDPOINT + "?query=" + URLEncoder.encode(sparql, StandardCharsets.UTF_8) + "&format=json";
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Accept", "application/sparql-results+json")
                    .header("User-Agent", USER_AGENT)
                    .timeout(Duration.ofSeconds(15))
                    .GET().build();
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
            if (!bindings.isArray() || bindings.isEmpty()) return WikidataCandidateInfo.empty();
            return parseCandidateBindings(bindings);
        } catch (Exception e) {
            log.warn("Failed to fetch Wikidata info for candidate '{}': {}", fullName, e.getMessage());
            return WikidataCandidateInfo.empty();
        }
    }

    /** Maps SPARQL result bindings to a {@link WikidataCandidateInfo} record. */
    private WikidataCandidateInfo parseCandidateBindings(JsonNode bindings) {
        String birthDate = null, birthPlace = null, nationality = null, party = null;
        String partyStartYear = null, imageUrl = null, wikipediaTitle = null;
        String twitterHandle = null, spouse = null, religion = null;
        String ethnicity = null, height = null, nickname = null;
        List<String> occupations = new ArrayList<>(), positionsHeld = new ArrayList<>();
        List<String> educatedAt = new ArrayList<>(), notableWorks = new ArrayList<>();
        List<String> awards = new ArrayList<>(), languages = new ArrayList<>();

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

        sleep(500);
        String description = wikipediaTitle != null ? fetchWikipediaDescription(wikipediaTitle) : null;

        return new WikidataCandidateInfo(
                description, birthDate, birthPlace, nationality, party, partyStartYear,
                List.copyOf(occupations), List.copyOf(positionsHeld), imageUrl, wikipediaTitle,
                List.copyOf(educatedAt), twitterHandle, List.copyOf(notableWorks),
                List.copyOf(awards), spouse, List.copyOf(languages),
                religion, ethnicity, height, nickname);
    }

    /** Builds the SPARQL query for a specific Wikidata entity. */
    private String buildCandidateQuery(String entityId) {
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
}
