package com.sem3_5.elections.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Response DTO carrying polling station data.
 */
/**
 * Response DTO carrying PollingStation data.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PollingStationResponse {
    private Long id;
    private String stationId;
    private String electionId;
    private String name;
    private Long municipalityId;
    private Long cast;
    private Long totalCounted;
    private Long invalidVotes;
    private Long blankVotes;
}
