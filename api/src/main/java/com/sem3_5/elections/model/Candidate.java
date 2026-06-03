package com.sem3_5.elections.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Currently a very minimal set of information is being tracked for each candidate.
 */
@Entity
@Table(name = "candidates", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"election_id", "party_id", "list_position"})
})
/**
 * JPA entity representing a Candidate in the domain model.
 */
@NoArgsConstructor
@Getter
@Setter
public class Candidate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "election_id")
    private Election election;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "party_id")
    private Party party;
    private Long listPosition;    // position number on the party list in the XML, e.g. 1 = top of list
    private String initials;     // e.g. "D." or "S.T.M."
    private String firstName;
    private String lastName;
    private String gender;       // "male" or "female"
    private String locality;     // candidate's qualifying address city, e.g. "Amsterdam"
    private boolean elected;
    private Long ranking;
    private String shortCode;
    private Long nationalVotes;

    @JsonIgnore
    @OneToMany(mappedBy = "candidate", fetch = FetchType.LAZY)
    private List<Votes> votes = new ArrayList<>();
}
