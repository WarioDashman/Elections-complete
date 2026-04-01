package com.sem3_5.elections.model;

import java.util.Objects;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;

/**
 * Currently a very minimal set of information is being tracked for each candidate.
 */
@Entity
@AllArgsConstructor
public class Candidate {
    @Id
    private Long id;
    private String partyId;
    private String firstName;
    private String lastName;
}
