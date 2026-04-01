package com.sem3_5.elections.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.*;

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
    private String name;
    private String electionId;
    private boolean elected;
    @OneToMany
    private List<Candidate> candidates = new ArrayList<>();
    @Transient
    private Map<String, Integer> votesPerConstituency = new HashMap<>();

    public void addVotes(String constituencyId, int votes) {
        votesPerConstituency.merge(constituencyId, votes, Integer::sum);
    }
}
