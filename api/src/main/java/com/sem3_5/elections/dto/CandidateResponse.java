package com.sem3_5.elections.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Response DTO carrying candidate data.
 * 
 * @author Glidden Walle
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CandidateResponse {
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
}
