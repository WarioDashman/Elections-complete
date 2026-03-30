package com.sem3_5.elections.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * For now, we only track the name and all the candidates for this party that are on one or more candidate lists.
 */
public class Party {
    private final String name;
    private final List<Candidate> candidates = new ArrayList<>();

    private final Map<String, Integer> votesPerConstituency = new HashMap<>();

    public Party(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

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

    public List<Candidate> getCandidates() {
        return candidates;
    }

    public void addVotes(String constituencyId, int votes) {
        votesPerConstituency.merge(constituencyId, votes, Integer::sum);
    }

    public Map<String, Integer> getVotesPerConstituency() {
        return votesPerConstituency;
    }
}
