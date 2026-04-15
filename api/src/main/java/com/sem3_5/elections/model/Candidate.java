package com.sem3_5.elections.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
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
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Candidate {
    @Id
    @EqualsAndHashCode.Include
    private Long id;
    private String partyId;
    private String firstName;
    private String lastName;
    private boolean elected;
    private int ranking;
    private String shortCode;

    @Transient
    private int nationalVotes;
}
