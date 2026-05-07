package com.sem3_5.elections.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PartyResponse {
    private Long id;
    private String name;
    private Long affiliationId;
    private String electionId;
    private boolean elected;
    private String logoUrl;
    private String websiteUrl;
    private String description;
}
