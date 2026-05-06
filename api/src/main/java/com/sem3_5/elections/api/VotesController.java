package com.sem3_5.elections.api;

import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.service.DutchElectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST controller responsible for handling vote-related requests for a specific election.
 * Provides endpoints to retrieve vote data aggregated at different levels (national, constituency, etc.).
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("elections/{electionId}/votes")
@Tag(name = "Votes", description = "Endpoints for retrieving vote results per election")
public class VotesController {
    private final DutchElectionService electionService;

    /**
     * Returns all votes grouped by constituency and party for a specific election.
     * @param electionId the election ID for which votes are requested.
     * @return 200 OK with vote map if election exists, 404 NOT_FOUND if election does not exist.
     */
    @GetMapping("votes")
    @Operation(summary = "Get all votes grouped by constituency and party")
    public ResponseEntity<Map<String, Map<String, Long>>> getVotes(@PathVariable String electionId) {
        log.debug("Fetching all votes for election: {}", electionId);
        Election election = electionService.getElection(electionId);
        
        if (election == null) {
            log.warn("Election not found: {}", electionId);
            return ResponseEntity.notFound().build();
        }
        
        Map<String, Map<String, Long>> votes = election.getConstituencyVotes();
        log.debug("Successfully retrieved votes for election: {} ({} constituencies)", electionId, votes.size());
        return ResponseEntity.ok(votes);
    }

    /**
     * Returns all votes for a specific constituency within an election.
     * @param electionId the election ID for which votes are requested.
     * @param constituencyId the constituency ID for which votes are requested.
     * @return 200 OK with vote map if found, 404 NOT_FOUND if election or constituency does not exist.
     */
    @GetMapping("constituencies/{constituencyId}/votes")
    @Operation(summary = "Get votes for a specific constituency")
    public ResponseEntity<Map<String, Long>> getVotesByConstituency(
            @PathVariable String electionId,
            @PathVariable String constituencyId) {
        log.debug("Fetching votes for constituency: {} in election: {}", constituencyId, electionId);
        
        Election election = electionService.getElection(electionId);
        if (election == null) {
            log.warn("Election not found: {}", electionId);
            return ResponseEntity.notFound().build();
        }
        
        Map<String, Long> constituencyVotes = election.getConstituencyVotes()
                .getOrDefault(constituencyId, null);
        
        if (constituencyVotes == null) {
            log.warn("Constituency not found: {} in election: {}", constituencyId, electionId);
            return ResponseEntity.notFound().build();
        }
        
        log.debug("Successfully retrieved votes for constituency: {} ({} parties)", 
                constituencyId, constituencyVotes.size());
        return ResponseEntity.ok(constituencyVotes);
    }
}
