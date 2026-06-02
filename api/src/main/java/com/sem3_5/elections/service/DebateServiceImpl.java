package com.sem3_5.elections.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.sem3_5.elections.dto.DebateResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Fetches upcoming debates from the Tweede Kamer OData API.
 * Results are cached for one hour.
 */
@Service
public class DebateServiceImpl extends AbstractTweedeKamerService implements DebateService {

    private static final Logger log = LoggerFactory.getLogger(DebateServiceImpl.class);
    private static final long CACHE_TTL = 60 * 60 * 1000L;

    private List<DebateResponse> cache = null;
    private long cacheTime = 0;

    @Override
    public List<DebateResponse> getUpcomingDebates() {
        if (cache != null && System.currentTimeMillis() - cacheTime < CACHE_TTL) {
            return cache;
        }
        cache = fetchDebates();
        cacheTime = System.currentTimeMillis();
        return cache;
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
        if (s.contains("plenair"))                               return "plenair";
        if (s.contains("commissie") || s.contains("wetgeving")) return "commissie";
        if (s.contains("vragenuur"))                             return "vragenuur";
        if (s.contains("stemming"))                              return "stemming";
        return "debat";
    }

    private String parseTime(String raw) {
        if (raw == null) return null;
        try {
            int tIdx = raw.indexOf('T');
            String timePart = tIdx >= 0 ? raw.substring(tIdx + 1) : raw;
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
}
