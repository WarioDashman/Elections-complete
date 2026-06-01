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

        logger.info("Generating constituency GeoJSON map");

        List<Constituency> constituencies = constituencyRepository.findAll();

        logger.debug("Loaded {} constituencies from database", constituencies.size());

        JsonNode geoFeatures;

        try (InputStream inputStream =
                     new ClassPathResource("maps/gemeente.geojson").getInputStream()) {

            JsonNode root = objectMapper.readTree(inputStream);
            geoFeatures = root.get("features");

        } catch (Exception e) {
            logger.error("Failed to load GeoJSON file", e);
            throw new RuntimeException("Failed to load GeoJSON file", e);
        }

        List<GeoJsonFeature> features = constituencies.stream()
                .map(constituency -> toFeature(constituency, geoFeatures))
                .filter(java.util.Objects::nonNull)
                .toList();

        logger.info("Successfully generated GeoJSON with {} features", features.size());

        return GeoJsonResponse.builder()
                .type("FeatureCollection")
                .features(features)
                .build();
    }

    private GeoJsonFeature toFeature(Constituency constituency, JsonNode geoFeatures) {

        logger.debug("Processing constituency: {}", constituency.getName());

        JsonNode geometry = loadGeometryFor(geoFeatures, constituency.getName());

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
            JsonNode features,
            String constituencyName
    ) {
        logger.debug(
                "Loading geometry for constituency: {}",
                constituencyName
        );
        try {
            for (JsonNode feature : features) {
                String geoName = feature
                        .get("properties")
                        .get("statnaam")
                        .asText();

                logger.info("GeoJSON naam: {}", geoName);

                if (normalize(geoName)
                        .equals(normalize(constituencyName))) {
                    logger.debug(
                            "Matched geometry for constituency: {}",
                            constituencyName
                    );
                    return feature.get("geometry");
                }
            }

            logger.warn(
                    "No matching geometry found for constituency: {}",
                    constituencyName
            );
            return null;
        } catch (Exception e) {
            logger.error(
                    "Failed to load geometry for constituency: {}",
                    constituencyName,
                    e
            );
            return null;
        }
    }

    private String normalize(String value) {

        return value
                .toLowerCase()
                .replaceAll("[^a-z]", "");
    }
}