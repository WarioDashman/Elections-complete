package com.sem3_5.elections.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Response DTO carrying map feature properties for a constituency.
 * 
 * @author Kyle Duttenhofer
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MapProperties {
    private Long id;
    private String name;
    private Long cast;
    private Long totalCounted;
    private Long invalidVotes;
    private Long blankVotes;
}
