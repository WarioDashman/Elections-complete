package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.GeoJsonResponse;
import com.sem3_5.elections.service.MapService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.web.bind.annotation.*;

/**
 * REST controller exposing GeoJSON map endpoints.
 *
 * @author Kyle Duttenhofer
 */
@RestController
@RequestMapping("/api/map")
@RequiredArgsConstructor
@Tag(name = "Map", description = "GeoJSON endpoints for map visualisations")
public class MapController {

    private static final Logger logger = LoggerFactory.getLogger(MapController.class);

    private final MapService mapService;

    /**
     * Returns a GeoJSON FeatureCollection of constituency boundaries enriched with
     * vote totals (cast, totalCounted, invalidVotes, blankVotes).
     *
     * @return GeoJSON FeatureCollection
     */
    @GetMapping("/constituencies")
    @Operation(summary = "Get constituency boundaries as a GeoJSON FeatureCollection")
    public GeoJsonResponse getMap() {

        logger.info("GET /api/map/constituencies called");

        GeoJsonResponse response = mapService.getConstituencyMap();

        logger.info(
                "GeoJSON map successfully returned with {} features",
                response.getFeatures() != null
                        ? response.getFeatures().size()
                        : 0
        );
        return response;
    }
}