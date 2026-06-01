package com.sem3_5.elections.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.sem3_5.elections.dto.GeoJsonFeature;
import com.sem3_5.elections.dto.GeoJsonResponse;
import com.sem3_5.elections.dto.MapProperties;
import com.sem3_5.elections.model.Constituency;
import com.sem3_5.elections.repository.ConstituencyRepository;

import lombok.RequiredArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.ArrayList;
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

    private static final Logger logger = LoggerFactory.getLogger(MapServiceImpl.class);

    private final ConstituencyRepository constituencyRepository;
    private final ObjectMapper objectMapper;

    @Override
    public GeoJsonResponse getConstituencyMap() {

        logger.info("Starting GeoJSON generation for constituencies");

        List<Constituency> constituencies = constituencyRepository.findAll();

        logger.info("Loaded {} constituencies from database", constituencies.size());
        logger.debug("Constituency sample (first 3): {}",
                constituencies.stream().limit(3).map(Constituency::getName).toList()
        );

        Map<String, JsonNode> geoMap;

        try (InputStream inputStream =
                     new ClassPathResource("maps/gemeente.geojson").getInputStream()) {

            logger.info("Loading GeoJSON file from resources");

            JsonNode root = objectMapper.readTree(inputStream);
            JsonNode geoFeatures = root.get("features");

            geoMap = new java.util.HashMap<>();

            for (JsonNode feature : geoFeatures) {
                String name = feature.get("properties").get("statnaam").asText();
                geoMap.put(normalize(name), feature.get("geometry"));
            }

            logger.info("GeoJSON loaded successfully with {} geometries", geoMap.size());

        } catch (Exception e) {
            logger.error("Failed to load GeoJSON file", e);
            throw new RuntimeException("Failed to load GeoJSON file", e);
        }

        List<GeoJsonFeature> features = constituencies.stream()
                .map(c -> toFeature(c, geoMap))
                .filter(java.util.Objects::nonNull)
                .toList();

        logger.info("GeoJSON generation completed with {} features", features.size());

        return GeoJsonResponse.builder()
                .type("FeatureCollection")
                .features(features)
                .build();
    }

    private GeoJsonFeature toFeature(
            Constituency constituency,
            Map<String, JsonNode> geoMap
    ) {

        logger.debug("Mapping constituency: {}", constituency.getName());

        JsonNode geometry = loadGeometryFor(geoMap, constituency.getName());

        if (geometry == null) {
            logger.warn("No geometry found for constituency: {}", constituency.getName());
            return null;
        }

        MapProperties props = MapProperties.builder()
                .id(constituency.getId())
                .name(constituency.getName())
                .cast(constituency.getCast())
                .totalCounted(constituency.getTotalCounted())
                .invalidVotes(constituency.getInvalidVotes())
                .blankVotes(constituency.getBlankVotes())
                .build();

        return GeoJsonFeature.builder()
                .type("Feature")
                .geometry(geometry)
                .properties(props)
                .build();
    }

    private JsonNode loadGeometryFor(
            Map<String, JsonNode> geoMap,
            String constituencyName
    ) {
        return geoMap.get(normalize(constituencyName));
    }

    private String normalize(String value) {
        return value.toLowerCase().replaceAll("[^a-z]", "");
    }
}