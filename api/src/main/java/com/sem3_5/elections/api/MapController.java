package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.GeoJsonResponse;
import com.sem3_5.elections.service.MapService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing GeoJSON map endpoints.
 *
 * @author Kyle Duttenhofer
 */
@RestController
@RequestMapping("/map")
@RequiredArgsConstructor
@Tag(name = "Map", description = "GeoJSON endpoints for map visualisations")
public class MapController {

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
        return mapService.getConstituencyMap();
    }
}
