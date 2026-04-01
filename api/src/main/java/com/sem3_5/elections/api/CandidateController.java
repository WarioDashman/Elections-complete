package com.sem3_5.elections.api;

import com.sem3_5.elections.model.Candidate;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.service.DutchElectionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * A controller that is responsible for handling Candidate related requests for a specific Party or Constituency
 * for specific election based on the election id.
 */
@RestController
@RequestMapping("elections/{electionId}")
public class CandidateController {
    private final DutchElectionService electionService;

    public CandidateController(DutchElectionService electionService) {
        this.electionService = electionService;
    }

    /**
     * Returns all the unique candidates that are associated with a specific party for a specific election
     * @param electionId the election-id for which the list of parties is requested.
     * @param partyId the party-id for which the unique candidates are requested.
     * @return all the unique candidates associated with the specified party for the specified election.
     */
    @GetMapping("parties/{partyId}/candidates")
    public List<Candidate> getParties(@PathVariable String electionId, @PathVariable String partyId) {
        Election election = electionService.getElection(electionId);
        return election == null ? List.of() : election.getParty(partyId).getCandidates().values().stream().toList();
    }
}
