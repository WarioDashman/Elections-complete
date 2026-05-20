package com.sem3_5.elections.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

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
    private Long nationalVotes;
    private String logoUrl;
    private String websiteUrl;
    private String description;
    private List<String> ideologies;
    private String politicalPosition;
    private Integer foundingYear;
    private String leader;
    private String headquarters;
    private String historyText;
    private String wikipediaUrl;
}
