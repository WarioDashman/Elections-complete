package com.sem3_5.elections.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * JPA entity representing a political party.
 */
@Entity
@Table(name = "parties", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"election_id", "affiliation_id"})
})
/**
 * JPA entity representing a Party in the domain model.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Party {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;
    @Column(name = "name", nullable = false)
    private String name;
    @Column(name = "affiliation_id")
    private Long affiliationId;
    @Column(name = "election_id", nullable = false)
    private String electionId;
    @Column(name = "elected", nullable = false)
    private boolean elected;
    @Column(name = "national_votes")
    private Long nationalVotes;

    @Transient
    private Map<String, Candidate> candidates = new HashMap<>();

    @Transient
    private Map<String, Long> votesPerConstituency = new HashMap<>();

    public void addVotes(String constituencyId, Long votes) {
        votesPerConstituency.merge(constituencyId, votes, (a, b) -> a + b);
    }

   public void addCandidate(Candidate candidate) {
        candidates.put(candidate.getId().toString(), candidate);
    }

    public List<Candidate> getCandidates() {
        return new ArrayList<>(this.candidates.values());
    }

    public Candidate getCandidateByListPosition(Long position) {
        for (Candidate candidate : candidates.values()) {
            if (position.equals(candidate.getListPosition())) {
                return candidate;
            }
        }
        return null;
    }
}
