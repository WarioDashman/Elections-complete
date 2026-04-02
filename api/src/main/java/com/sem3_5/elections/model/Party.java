package com.sem3_5.elections.model;

import java.util.ArrayList;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * For now, we only track the name and all the candidates for this party that are on one or more candidate lists.
 */

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Party {
    @Id
    private String id;
    private String name;
    private String electionId;
    private boolean elected;

    @OneToMany(mappedBy = "partyId")
    private Map<String, Candidate> candidates = new HashMap<>();

    @Transient
    private Map<String, Integer> votesPerConstituency = new HashMap<>();

    public void addVotes(String constituencyId, int votes) {
        votesPerConstituency.merge(constituencyId, votes, Integer::sum);
    }

   public void addCandidate(Candidate candidate) {
        candidates.put(candidate.getId().toString(), candidate);
    }

    public List<Candidate> getCandidates() {
        return new ArrayList<>(this.candidates.values());
    }


}
