package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.GeoJsonResponse;

public interface IMapService {

    GeoJsonResponse getConstituencyMap();
}