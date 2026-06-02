package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.GeoJsonResponse;

/**
 * Service interface defining map (GeoJSON) business operations.
 */
public interface MapService {

    /**
     * Returns a GeoJSON FeatureCollection of constituency boundaries, each enriched
     * with vote totals (cast, totalCounted, invalidVotes, blankVotes).
     *
     * @return GeoJSON FeatureCollection response
     */
    GeoJsonResponse getConstituencyMap();

}