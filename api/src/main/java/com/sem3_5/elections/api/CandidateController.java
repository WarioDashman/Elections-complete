package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.CandidateResponse;
import com.sem3_5.elections.exceptions.ResourceNotFoundException;
import com.sem3_5.elections.mapper.CandidateMapper;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.service.DutchElectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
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
@RequiredArgsConstructor
@RequestMapping("elections/{electionId}")
@Tag(name = "Candidates", description = "Endpoints for retrieving candidates per party and election")
public class CandidateController {
    private final DutchElectionService electionService;
    private final CandidateMapper candidateMapper;

    /**
     * Returns all the unique candidates that are associated with a specific party for a specific election
     * @param electionId the election-id for which the list of parties is requested.
     * @param partyId the party-id for which the unique candidates are requested.
     * @return all the unique candidates associated with the specified party for the specified election.
     */
    @GetMapping("parties/{partyId}/candidates")
    @Operation(summary = "Get all candidates for a party in an election")
    public ResponseEntity<List<CandidateResponse>> getCandidates(@PathVariable String electionId, @PathVariable String partyId) {
        Election election = electionService.getElection(electionId);

        if (election == null) {
            throw new ResourceNotFoundException("Election not found: " + electionId);
        }

        Party party = election.getParty(partyId);

        if (party == null) {
            throw new ResourceNotFoundException("Party not found: " + partyId);
        }

        return ResponseEntity.ok(candidateMapper.toResponseList(party.getCandidates()));
    }
}
