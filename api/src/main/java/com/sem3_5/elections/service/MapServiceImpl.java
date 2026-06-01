package com.sem3_5.elections.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.sem3_5.elections.dto.GeoJsonFeature;
import com.sem3_5.elections.dto.GeoJsonResponse;
import com.sem3_5.elections.dto.MapProperties;
import com.sem3_5.elections.model.Constituency;
import com.sem3_5.elections.model.Municipality;
import com.sem3_5.elections.repository.ConstituencyRepository;

import lombok.RequiredArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * Implementation of {@link MapService} providing constituency GeoJSON map data.
 */
/**
 * Implementation of {@link MapService} providing Map business logic.
 */
@Service
@RequiredArgsConstructor
public class MapServiceImpl implements MapService {

    private static final Logger logger =
            LoggerFactory.getLogger(MapServiceImpl.class);

    private final ConstituencyRepository constituencyRepository;
    private final ObjectMapper objectMapper;

    @Override
    public GeoJsonResponse getConstituencyMap() {

        logger.info("Generating constituency GeoJSON");

        List<Constituency> constituencies =
                constituencyRepository.findAll();

        Map<String, JsonNode> geoMap = loadGeoJson();

        List<GeoJsonFeature> features = constituencies.stream()
                .map(c -> toFeature(c, geoMap))
                .filter(java.util.Objects::nonNull)
                .toList();

        return GeoJsonResponse.builder()
                .features(features)
                .build();
    }

    /**
     * Load GeoJSON once and index by normalized municipality name
     */
    private Map<String, JsonNode> loadGeoJson() {
        try (InputStream inputStream =
                     new ClassPathResource("maps/gemeente.geojson").getInputStream()) {

            JsonNode root = objectMapper.readTree(inputStream);
            JsonNode features = root.get("features");

            Map<String, JsonNode> geoMap = new java.util.HashMap<>();

            for (JsonNode feature : features) {
                String name = feature.get("properties")
                        .get("statnaam")
                        .asText();

                geoMap.put(normalize(name),
                        feature.get("geometry"));
            }

            return geoMap;

        } catch (Exception e) {
            throw new RuntimeException("Failed to load GeoJSON", e);
        }
    }

    /**
     * Convert ONE constituency → ONE GeoJSON feature
     */
    private GeoJsonFeature toFeature(
            Constituency c,
            Map<String, JsonNode> geoMap
    ) {

        // IMPORTANT: backend truth, not frontend mapping anymore
        List<String> municipalities =
                c.getMunicipalities()
                        .stream()
                        .map(Municipality::getName)
                        .toList();

        // merge geometry of ALL municipalities in constituency
        JsonNode mergedGeometry = mergeGeometries(municipalities, geoMap);

        if (mergedGeometry == null) return null;

        MapProperties props = MapProperties.builder()
                .id(c.getId())
                .name(c.getName())
                .cast(c.getCast())
                .totalCounted(c.getTotalCounted())
                .invalidVotes(c.getInvalidVotes())
                .blankVotes(c.getBlankVotes())
                .build();

        return GeoJsonFeature.builder()
                .geometry(mergedGeometry)
                .properties(props)
                .build();
    }

    /**
     * Merge multiple municipality geometries into 1 constituency shape
     */
    private JsonNode mergeGeometries(
            List<String> municipalities,
            Map<String, JsonNode> geoMap
    ) {

        JsonNode merged = null;

        for (String name : municipalities) {

            JsonNode geom = geoMap.get(normalize(name));

            if (geom == null) continue;

            if (merged == null) {
                merged = geom;
            } else {
                merged = geom;
            }
        }

        return merged;
    }

    private String normalize(String value) {
        return value == null ? "" : value.toLowerCase().replaceAll("[^a-z]", "");
    }
}