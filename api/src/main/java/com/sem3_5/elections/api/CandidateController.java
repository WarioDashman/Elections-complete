package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.CandidateDTO;
import com.sem3_5.elections.exceptions.ResourceNotFoundException;
import com.sem3_5.elections.model.Candidate;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.service.DutchElectionService;
import com.sem3_5.elections.service.ICandidateService;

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
@RequestMapping("/elections")
public class CandidateController {
    private final ICandidateService candidateService;
    private final DutchElectionService electionService;

    /**
     * Returns all the unique candidates that are associated with a specific party for a specific election
     * @param electionId the election-id for which the list of parties is requested.
     * @param partyId the party-id for which the unique candidates are requested.
     * @return all the unique candidates associated with the specified party for the specified election.
     */
    
    @GetMapping("/candidates")
    public List<Candidate> getAllCandidates() {
        return candidateService.getAllCandidates();
    }

    @GetMapping("/{electionId}/parties/{partyId}/candidates")
    public ResponseEntity<List<CandidateDTO>> getCandidates(
        @PathVariable String electionId,
        @PathVariable String partyId
    ) {
        Election election = electionService.getElection(electionId);

        if (election == null) {
            throw new ResourceNotFoundException("Election not found: " + electionId);
        }

        if (election.getParty(partyId) == null) {
            throw new ResourceNotFoundException("Party not found: " + partyId);
        }

        List<CandidateDTO> result = election.getParty(partyId).getCandidates()
            .stream()
            .map(c -> new CandidateDTO(
                c.getId(),
                c.getFirstName(),
                c.getLastName(),
                c.getNationalVotes()
            ))
            .toList();

        return ResponseEntity.ok(result);
    }
}
