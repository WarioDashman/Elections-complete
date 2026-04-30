package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.PartyResponse;
import com.sem3_5.elections.exceptions.ResourceNotFoundException;
import com.sem3_5.elections.mapper.PartyMapper;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.service.DutchElectionService;
import com.sem3_5.elections.service.IPartyService;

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
 * A controller that is responsible for handling Party related requests for a given election, based on the
 * election id.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/parties")
@Tag(name = "Parties", description = "Endpoints for retrieving political parties per election")
public class PartyController {
    private final IPartyService partyService;
    private final DutchElectionService electionService;
    private final PartyMapper partyMapper;

    /**
     * Returns a list of all the parties involved in a specific election.
     * @param electionId the election-id for which the list of parties is requested.
     * @return a list with all the parties for the specified election, or an empty list
     * in case there is no election with the specified id.
     */
    @GetMapping("{electionId}")
    @Operation(summary = "Get all parties for an election")
    public ResponseEntity<List<PartyResponse>> getAllParties(@PathVariable String electionId) {
        return ResponseEntity.ok(partyMapper.toResponseList(partyService.getAllParties(electionId)));
    }

    /**
     * Returns the party with the specified id for a specific election.
     * @param electionId the election-id for which the party is requested.
     * @param partyId the id of the party that is requested.
     * @return the party with the specified id for the specified election, or null if there is no such party or election.
     */
    @GetMapping("{electionId}/{partyId}")
    @Operation(summary = "Get a specific party by election and party ID")
    public ResponseEntity<PartyResponse> getParty(@PathVariable String electionId, @PathVariable String partyId) {
        Election election = electionService.getElection(electionId);

        if (election == null) {
            throw new ResourceNotFoundException("Election not found: " + electionId);
        }

        Party party = election.getParty(partyId);

        if (party == null) {
            throw new ResourceNotFoundException("Party not found: " + partyId);
        }

        return ResponseEntity.ok(partyMapper.toResponse(party));
    }
}
