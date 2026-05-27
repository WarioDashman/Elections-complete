package com.sem3_5.elections.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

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
