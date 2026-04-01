package com.sem3_5.elections.api;

import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.service.DutchElectionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * A controller that is responsible for handling Votes related requests for a specific election.
 */
@RestController
@RequestMapping("elections/{electionId}")
public class VotesController {
    private final DutchElectionService electionService;

    public VotesController(DutchElectionService electionService) {
        this.electionService = electionService;
    }

    /**
     * Returns all votes grouped by constituency and party for a specific election.
     * @param electionId the election-id for which the votes are requested.
     * @return a map of constituency to party-votes, or an empty map if the election does not exist.
     */
    @GetMapping("votes")
    public Map<String, Map<String, Integer>> getVotes(@PathVariable String electionId) {
        Election election = electionService.getElection(electionId);
        return election == null ? Map.of() : election.getConstituencyVotes();
    }

    /**
     * Returns all votes for a specific constituency within an election.
     * @param electionId the election-id for which the votes are requested.
     * @param constituencyId the constituency-id for which the votes are requested.
     * @return a map of party to valid votes for the specified constituency, or an empty map if not found.
     */
    @GetMapping("constituencies/{constituencyId}/votes")
    public Map<String, Integer> getVotesByConstituency(
            @PathVariable String electionId,
            @PathVariable String constituencyId) {
        Election election = electionService.getElection(electionId);
        if (election == null) return Map.of();
        return election.getConstituencyVotes().getOrDefault(constituencyId, Map.of());
    }
}
