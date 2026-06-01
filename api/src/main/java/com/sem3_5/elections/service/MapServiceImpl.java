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
     * Creates a MultiPolygon or GeometryCollection containing all municipality geometries
     */
    private JsonNode mergeGeometries(
            List<String> municipalities,
            Map<String, JsonNode> geoMap
    ) {

        List<JsonNode> geometries = new java.util.ArrayList<>();

        for (String name : municipalities) {

            JsonNode geom = geoMap.get(normalize(name));

            if (geom == null) continue;

            geometries.add(geom);
        }

        if (geometries.isEmpty()) {
            return null;
        }

        if (geometries.size() == 1) {
            return geometries.get(0);
        }

        // Create a GeometryCollection to combine multiple geometries
        return createGeometryCollection(geometries);
    }

    /**
     * Creates a GeoJSON GeometryCollection from multiple geometries
     */
    private JsonNode createGeometryCollection(List<JsonNode> geometries) {
        List<Object> geometriesArray = new java.util.ArrayList<>();

        for (JsonNode geom : geometries) {
            try {
                geometriesArray.add(objectMapper.treeToValue(geom, Object.class));
            } catch (Exception e) {
                logger.warn("Failed to convert geometry", e);
            }
        }

        com.fasterxml.jackson.databind.node.ObjectNode collection =
                objectMapper.createObjectNode();
        collection.put("type", "GeometryCollection");
        collection.set("geometries", objectMapper.valueToTree(geometriesArray));

        return collection;
    }

    private String normalize(String value) {
        return value == null ? "" : value.toLowerCase().replaceAll("[^a-z]", "");
    }
}