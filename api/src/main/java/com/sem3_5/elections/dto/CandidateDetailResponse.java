package com.sem3_5.elections.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Response DTO carrying detailed candidate data, including Wikidata-enriched information.
 * 
 * @author Glidden Walle
 * @author Ali Bahadur
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CandidateDetailResponse {

    // --- From database ---
    private Long id;
    private String electionId;
    private Long listPosition;
    private String partyName;
    private String initials;
    private String firstName;
    private String lastName;
    private String gender;
    private String locality;
    private boolean elected;
    private Long ranking;
    private String shortCode;
    private Long nationalVotes;

    // --- From Wikidata / Wikipedia ---
    private String description;
    private String birthDate;
    private String birthPlace;
    private String nationality;
    private String wikidataParty;
    private String partyStartYear;
    private List<String> occupations;
    private List<String> positionsHeld;
    private String imageUrl;
    private String wikipediaTitle;
    private List<String> educatedAt;
    private String twitterHandle;
    private List<String> notableWorks;
    private List<String> awards;
    private String spouse;
    private List<String> languages;
    private String religion;
    private String ethnicity;
    private String height;
    private String nickname;
}
