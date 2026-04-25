package com.sem3_5.elections.api;

import com.sem3_5.elections.exceptions.ResourceNotFoundException;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.service.DutchElectionService;
import com.sem3_5.elections.service.IPartyService;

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
public class PartyController {
    private final IPartyService partyService;
    private final DutchElectionService electionService;

    /**
     * Returns a list of all the parties involved in a specific election.
     * @param electionId the election-id for which the list of parties is requested.
     * @return a list with all the parties for the specified election, or an empty list
     * in case there is no election with the specified id.
     */
    @GetMapping("{electionId}")
    public ResponseEntity<List<Party>> getAllParties(@PathVariable String electionId) {
        return ResponseEntity.ok(partyService.getAllParties(electionId));
    }

    /**
     * Returns the party with the specified id for a specific election.
     * @param electionId the election-id for which the party is requested.
     * @param partyId the id of the party that is requested.
     * @return the party with the specified id for the specified election, or null if there is no such party or election.
     */
    @GetMapping("{electionId}/{partyId}")
    public ResponseEntity<Party> getParty(@PathVariable String electionId, @PathVariable String partyId) {
        Election election = electionService.getElection(electionId);

        if (election == null) {
            throw new ResourceNotFoundException("Election not found: " + electionId);
        }

        Party party = election.getParty(partyId);

        if (party == null) {
            throw new ResourceNotFoundException("Party not found: " + partyId);
        }

        return ResponseEntity.ok(party);
    }
}
