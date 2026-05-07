package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.PartyResponse;
import com.sem3_5.elections.exceptions.ResourceNotFoundException;
import com.sem3_5.elections.mapper.PartyMapper;
import com.sem3_5.elections.repository.PartyRepository;
import com.sem3_5.elections.service.IPartyService;
import com.sem3_5.elections.service.WikidataService;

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
    private final PartyMapper partyMapper;
    private final PartyRepository partyRepository;
    private final WikidataService wikidataService;

    /**
     * Returns a list of all the parties involved in a specific election.
     * @param electionId the election-id for which the list of parties is requested.
     * @return a list with all the parties for the specified election, or an empty list
     * in case there is no election with the specified id.
     */
    @GetMapping("{electionId}")
    @Operation(summary = "Get all parties for an election")
    public ResponseEntity<List<PartyResponse>> getAllParties(@PathVariable String electionId) {
        List<PartyResponse> parties = partyService.getAllParties(electionId).stream()
                .map(p -> partyMapper.toEnrichedResponse(p, wikidataService.getPartyInfo(p.getName())))
                .toList();
        return ResponseEntity.ok(parties);
    }

    /**
     * Returns the party with the specified name for a specific election.
     * @param electionId the election-id for which the party is requested.
     * @param partyId the name of the party that is requested.
     * @return the party with the specified name for the specified election.
     */
    @GetMapping("{electionId}/{partyId}")
    @Operation(summary = "Get a specific party by election and party name")
    public ResponseEntity<PartyResponse> getParty(@PathVariable String electionId, @PathVariable String partyId) {
        return partyRepository.findByElectionIdAndName(electionId, partyId)
                .map(p -> partyMapper.toEnrichedResponse(p, wikidataService.getPartyInfo(p.getName())))
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Party not found: " + partyId));
    }
}
