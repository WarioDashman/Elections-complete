package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.ChesPartyResponse;
import com.sem3_5.elections.utils.csv.ChesTransformer;
import jakarta.annotation.PostConstruct;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Loads and caches party-level data from the Chapel Hill Expert Survey (CHES) 2024 CSV file.
 *
 * <p>The CSV is read once at application startup from the classpath resource configured
 * by {@code ches.data.path}. If the file is absent the service logs a warning and returns
 * an empty list — the application still starts normally.
 *
 * <p>Netherlands rows are identified by the {@code cname} column containing "netherlands"
 * (case-insensitive). The column name is also tried as {@code country_name} and
 * {@code country} as fallbacks for different CHES wave formats.
 */
/**
 * Implementation of {@link ChesService} providing Ches business logic.
 */
@Service
public class ChesServiceImpl implements ChesService {

    private static final Logger log = LoggerFactory.getLogger(ChesServiceImpl.class);
    /** CHES 2024 uses numeric country IDs; Netherlands = 10. */
    private static final String NL_COUNTRY_ID = "10";

    @Value("${ches.data.path:classpath:ches/CHES_2024.csv}")
    private Resource chesFile;

    private List<ChesPartyResponse> nlParties = List.of();

    @PostConstruct
    public void load() {
        if (!chesFile.exists()) {
            log.warn("CHES data file not found at '{}'. Place CHES_2024.csv there and restart. " +
                     "Endpoint /ches/nl-parties will return an empty list until then.", chesFile);
            return;
        }

        try (Reader reader = new InputStreamReader(chesFile.getInputStream(), StandardCharsets.UTF_8);
             CSVParser parser = CSVFormat.DEFAULT
                     .builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .setTrim(true)
                     .setIgnoreEmptyLines(true)
                     .build()
                     .parse(reader)) {

            List<ChesPartyResponse> result = new ArrayList<>();

            for (CSVRecord record : parser) {
                if (!isNetherlands(record)) continue;

                ChesPartyResponse party = ChesTransformer.transform(record);
                if (party.partyAbbrev() == null || party.partyAbbrev().isBlank()) continue;

                result.add(party);
            }

            nlParties = Collections.unmodifiableList(result);
            log.info("Loaded {} Dutch party entries from CHES 2024", nlParties.size());

        } catch (Exception e) {
            log.error("Failed to load CHES data from '{}': {}", chesFile, e.getMessage(), e);
        }
    }

    /** Returns the list of Dutch parties from the CHES 2024 dataset. */
    public List<ChesPartyResponse> getNlParties() {
        return nlParties;
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    /**
     * Checks if a CSV row belongs to the Netherlands.
     * CHES 2024 uses a numeric country column (Netherlands = "10").
     * Older waves used a "cname" column with the string "netherlands".
     */
    private boolean isNetherlands(CSVRecord record) {
        // Numeric country ID (CHES 2024 format)
        if (record.isMapped("country")) {
            String val = record.get("country").trim();
            if (NL_COUNTRY_ID.equals(val)) return true;
        }
        // String country name (older CHES wave format)
        for (String col : List.of("cname", "country_name")) {
            if (record.isMapped(col)) {
                String val = record.get(col).trim().toLowerCase();
                if (val.equals("netherlands") || val.startsWith("nether")) return true;
            }
        }
        return false;
    }
}
