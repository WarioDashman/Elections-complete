package com.sem3_5.elections.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.persistence.Entity;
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
    private String name;
    private String electionId;
    private List<Candidate> candidates = new ArrayList<>();

    private Map<String, Integer> votesPerConstituency = new HashMap<>();

    public boolean addCandidate(Candidate candidate) {
        // Currently we only check the last name in order to prevent any duplicates
        // TODO use the proper Java way to get rid of duplicates.
        for (Candidate c : candidates) {
            if (c.getLastName().equals(candidate.getLastName())) {
                return false;
            }
        }
        return candidates.add(candidate);
    }

    public void addVotes(String constituencyId, int votes) {
        votesPerConstituency.merge(constituencyId, votes, Integer::sum);
    }
}
