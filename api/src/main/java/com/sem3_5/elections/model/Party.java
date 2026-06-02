package com.sem3_5.elections.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "election_id", nullable = false)
    private Election election;

    @Column(name = "elected", nullable = false)
    private boolean elected;
    
    @Column(name = "national_votes")
    private Long nationalVotes;

    /**
     * Candidates belonging to this party. Managed by the owning {@link Candidate#party} FK.
     * Loaded lazily to avoid fetching thousands of candidates when a party is queried.
     */
    @OneToMany(mappedBy = "party", fetch = FetchType.LAZY)
    private List<Candidate> candidates = new ArrayList<>();

    @Transient
    private Map<String, Long> votesPerConstituency = new HashMap<>();

    public void addVotes(String constituencyId, Long votes) {
        votesPerConstituency.merge(constituencyId, votes, (a, b) -> a + b);
    }

    public void addCandidate(Candidate candidate) {
        candidates.add(candidate);
    }

    public List<Candidate> getCandidates() {
        return new ArrayList<>(this.candidates);
    }

    public Candidate getCandidateByListPosition(Long position) {
        for (Candidate candidate : candidates) {
            if (position.equals(candidate.getListPosition())) {
                return candidate;
            }
        }
        return null;
    }
}
