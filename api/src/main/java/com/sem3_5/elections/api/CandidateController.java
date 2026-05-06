package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.CandidateResponse;
import com.sem3_5.elections.exceptions.ResourceNotFoundException;
import com.sem3_5.elections.mapper.CandidateMapper;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.service.DutchElectionService;
import com.sem3_5.elections.service.ICandidateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("elections/{electionId}")
@Tag(name = "Candidates", description = "Endpoints for retrieving candidates per party and election")
public class CandidateController {
    private final DutchElectionService electionService;
    private final CandidateMapper candidateMapper;
    private final ICandidateService candidateService;

    @GetMapping("/candidates")
    @Operation(summary = "Get all candidates for an election")
    public ResponseEntity<List<CandidateResponse>> getAllCandidates(@PathVariable String electionId) {
        return ResponseEntity.ok(candidateMapper.toResponseList(candidateService.getAllCandidates()));
    }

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
