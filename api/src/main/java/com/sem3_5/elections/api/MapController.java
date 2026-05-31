package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.GeoJsonResponse;
import com.sem3_5.elections.service.MapService;
import lombok.RequiredArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.web.bind.annotation.*;

/**
 * REST controller exposing map (GeoJSON) endpoints.
 * 
 * @author Kyle Duttenhofer
 */
@RestController
@RequestMapping("/api/map")
@RequiredArgsConstructor
public class MapController {

    private static final Logger logger = LoggerFactory.getLogger(MapController.class);

    private final MapService mapService;

    @GetMapping("/constituencies")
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