package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.PartyResponse;
import com.sem3_5.elections.exceptions.ResourceNotFoundException;
import com.sem3_5.elections.mapper.PartyMapper;
import com.sem3_5.elections.service.PartyService;
import com.sem3_5.elections.service.WikidataService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing endpoints for retrieving political parties per election,
 * enriched with live Wikidata information.
 *
 * @author Meshano Fransman
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/parties")
@Tag(name = "Parties", description = "Endpoints for retrieving political parties per election")
public class PartyController {
    private final PartyService partyService;
    private final PartyMapper partyMapper;
    private final WikidataService wikidataService;
    private static final Logger logger = LoggerFactory.getLogger(PartyController.class);

    /**
     * Returns all parties that participated in the given election, each enriched with
     * Wikidata information (description, logo, etc.).
     *
     * @param electionId the election identifier (e.g. "TK2023")
     * @return list of enriched party responses, or an empty list if no parties found
     */
    @GetMapping("{electionId}")
    @Operation(summary = "Get all parties for an election year")
    public ResponseEntity<List<PartyResponse>> getAllParties(@PathVariable String electionId) {
        logger.info("Received request for all parties in election {}", electionId);

        List<PartyResponse> parties = partyService.getAllParties(electionId).stream()
                .map(p -> partyMapper.toEnrichedResponse(p, wikidataService.getPartyInfo(p.getName())))
                .toList();

        logger.info("Returning {} parties for election {}", parties.size(), electionId);

        return ResponseEntity.ok(parties);
    }

    /**
     * Returns a specific party by election and party name, enriched with Wikidata information.
     * Returns 404 if the party does not exist in the given election.
     *
     * @param electionId the election identifier (e.g. "TK2023")
     * @param partyId    the party name used as identifier (e.g. "D66")
     * @return the enriched party response
     */
    @GetMapping("{electionId}/{partyId}")
    @Operation(summary = "Get a specific party by election and party name")
    public ResponseEntity<PartyResponse> getParty(@PathVariable String electionId, @PathVariable String partyId) {
        logger.info("Received request for party '{}' in election '{}'", partyId, electionId);

        return partyService.getPartyById(electionId, partyId)
                .map(p -> { logger.info("Party '{}' found in election '{}'", partyId, electionId);
                    return partyMapper.toEnrichedResponse(p, wikidataService.getPartyInfo(p.getName()));})
                .map(ResponseEntity::ok)
                .orElseThrow(() -> {
                    logger.warn("Party '{}' not found in election '{}'", partyId, electionId);
                    return new ResourceNotFoundException("Party not found: " + partyId);});
    }
}
