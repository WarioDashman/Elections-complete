package com.sem3_5.elections.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.sem3_5.elections.dto.FractieResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Fetches active fracties (party groups) with live seat counts
 * from the Tweede Kamer OData API.
 * Results are cached for one hour.
 */
@Service
public class FractieServiceImpl extends AbstractTweedeKamerService implements FractieService {

    private static final Logger log = LoggerFactory.getLogger(FractieServiceImpl.class);
    private static final long CACHE_TTL = 60 * 60 * 1000L;

    private List<FractieResponse> cache = null;
    private long cacheTime = 0;

    @Override
    public List<FractieResponse> getActiveFracties() {
        if (cache != null && !cache.isEmpty() && System.currentTimeMillis() - cacheTime < CACHE_TTL) {
            return cache;
        }
        cache = fetchFracties();
        cacheTime = System.currentTimeMillis();
        return cache;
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
                result.add(new FractieResponse(
                        afkorting, textOf(item, "NaamNL"), textOf(item, "NaamEN"), zetels, stemmen));
            }

            result.sort((a, b) -> Integer.compare(b.aantalZetels(), a.aantalZetels()));
            log.info("Loaded {} active fracties", result.size());
            return result;

        } catch (Exception e) {
            log.warn("Failed to fetch fracties: {}", e.getMessage());
            return List.of();
        }
    }
}
