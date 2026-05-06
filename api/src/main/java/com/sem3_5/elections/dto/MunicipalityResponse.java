package com.sem3_5.elections.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MunicipalityResponse {
    private Long id;
    private String electionId;
    private String name;
    private Long cast;
    private Long totalCounted;
    private Long invalidVotes;
    private Long blankVotes;
}
