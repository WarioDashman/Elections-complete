package com.sem3_5.elections.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO carrying a GeoJSON FeatureCollection.
 * 
 * @author Kyle Duttenhofer
 */
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GeoJsonResponse {
    @Builder.Default
    private String type = "FeatureCollection";
    private List<GeoJsonFeature> features;
}
