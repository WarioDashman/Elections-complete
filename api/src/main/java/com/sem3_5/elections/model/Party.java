package com.sem3_5.elections.model;

import java.util.ArrayList;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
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
    private String id;           // the party name/appellation e.g. "VVD" — serves as the unique identifier
    private int affiliationId;   // the numeric Id from AffiliationIdentifier in the vote XML files, e.g. 1
    private String electionId;
    private boolean elected;

    @Transient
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

    public Candidate getCandidateByListPosition(int position) {
        for (Candidate candidate : candidates.values()) {
            if (candidate.getListPosition() == position) {
                return candidate;
            }
        }
        return null;
    }
}
