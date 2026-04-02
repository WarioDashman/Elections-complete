package com.sem3_5.elections.model;

import java.util.Objects;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * Currently a very minimal set of information is being tracked for each candidate.
 */
@Entity
@AllArgsConstructor
@Getter
@Setter
public class Candidate {
    @Id
    private Long id;
    private String partyId;
    private String firstName;
    private String lastName;
    private boolean elected;
    private int ranking;
}
