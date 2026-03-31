package com.sem3_5.elections.model;

import java.util.Objects;

import jakarta.persistence.Entity;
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
    private String id;
    private String partyId;
    private String firstName;
    private String lastName;
}
