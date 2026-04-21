package com.sem3_5.elections.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Currently a very minimal set of information is being tracked for each candidate.
 */
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Candidate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String partyId;
    private int listPosition;    // position number on the party list in the XML, e.g. 1 = top of list
    private String initials;     // e.g. "D." or "S.T.M."
    private String firstName;
    private String lastName;
    private String gender;       // "male" or "female"
    private String locality;     // candidate's qualifying address city, e.g. "Amsterdam"
    private boolean elected;
    private int ranking;
    private String shortCode;

    @Transient
    private int nationalVotes;
}
