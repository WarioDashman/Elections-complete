package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.GeoJsonResponse;

/**
 * Service interface defining map (GeoJSON) business operations.
 */
public interface MapService {

    GeoJsonResponse getConstituencyMap();
}