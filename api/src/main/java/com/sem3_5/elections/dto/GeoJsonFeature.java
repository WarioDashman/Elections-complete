package com.sem3_5.elections.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Response DTO carrying a single GeoJSON feature with geometry and properties.
 * 
 * @author Kyle Duttenhofer
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GeoJsonFeature {
    @Builder.Default
    private String type = "Feature";
    private Object geometry;
    private MapProperties properties;
}
