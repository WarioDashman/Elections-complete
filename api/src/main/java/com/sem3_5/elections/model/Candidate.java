package com.sem3_5.elections.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Currently a very minimal set of information is being tracked for each candidate.
 */
@Entity
@AllArgsConstructor
@Table(name = "candidates", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"election_id", "party_id", "list_position"})
})
@NoArgsConstructor
@Getter
@Setter
public class Candidate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "election_id")
    private String electionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "party_id")
    private Party party;

    @Column(name = "party_id", insertable = false, updatable = false)
    private String partyId;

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
}
