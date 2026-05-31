package com.sem3_5.elections.api;

import com.sem3_5.elections.model.Votes;
import com.sem3_5.elections.repository.VotesRepository;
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
import java.util.Map;
import java.util.stream.Collectors;

/**
 * REST controller exposing votes endpoints.
 * 
 * @author Ali Bahadur
 * @author Kyle Duttenhofer
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("elections/{electionId}/votes")
@Tag(name = "Votes", description = "Endpoints for retrieving vote results per election")
public class VotesController {

    private final DutchElectionService electionService;
    private final VotesRepository votesRepository;

    private boolean electionExists(String electionId) {
        return electionService.electionExists(electionId);
    }

    private Map<String, Long> toPartyMap(List<Votes> votes) {
        return votes.stream().collect(
                Collectors.toMap(v -> v.getParty().getName(), Votes::getValidVotes, (a, b) -> a + b));
    }

    private Map<Long, Long> toCandidateMap(List<Votes> votes) {
        return votes.stream().collect(
                Collectors.toMap(v -> v.getCandidate().getId(), Votes::getValidVotes, (a, b) -> a + b));
    }

    /**
     * Returns all party votes for the given election, grouped by constituency name and then
     * by party name.
     *
     * @param electionId the election identifier (e.g. "TK2023")
     * @return nested map of constituency → party → total valid votes, or 404 if the
     *         election does not exist
     */
    @GetMapping
    @Operation(summary = "Get all party votes grouped by constituency")
    public ResponseEntity<Map<String, Map<String, Long>>> getAllVotes(@PathVariable String electionId) {
        if (!electionExists(electionId)) return ResponseEntity.notFound().build();

        Map<String, Map<String, Long>> result = votesRepository.findAllPartyVotesByElection(electionId)
                .stream()
                .collect(Collectors.groupingBy(
                        v -> v.getConstituency().getName(),
                        Collectors.toMap(v -> v.getParty().getName(), Votes::getValidVotes, (a, b) -> a + b)));

        return ResponseEntity.ok(result);
    }

    /**
     * Returns party votes for the given constituency within an election.
     *
     * @param electionId       the election identifier (e.g. "TK2023")
     * @param constituencyName the constituency name
     * @return map of party name → total valid votes, or 404 if not found
     */
    @GetMapping("constituencies/{constituencyName}/votes")
    @Operation(summary = "Get party votes for a specific constituency")
    public ResponseEntity<Map<String, Long>> getPartyVotesByConstituency(
            @PathVariable String electionId,
            @PathVariable String constituencyName) {
        if (!electionExists(electionId)) return ResponseEntity.notFound().build();

        List<Votes> votes = votesRepository.findPartyVotesByConstituency(electionId, constituencyName);
        if (votes.isEmpty()) return ResponseEntity.notFound().build();

        return ResponseEntity.ok(toPartyMap(votes));
    }

    /**
     * Returns candidate votes for the given constituency within an election.
     *
     * @param electionId       the election identifier (e.g. "TK2023")
     * @param constituencyName the constituency name
     * @return map of candidate ID → total valid votes, or 404 if not found
     */
    @GetMapping("constituencies/{constituencyName}/candidate-votes")
    @Operation(summary = "Get candidate votes for a specific constituency")
    public ResponseEntity<Map<Long, Long>> getCandidateVotesByConstituency(
            @PathVariable String electionId,
            @PathVariable String constituencyName) {
        if (!electionExists(electionId)) return ResponseEntity.notFound().build();

        List<Votes> votes = votesRepository.findCandidateVotesByConstituency(electionId, constituencyName);
        if (votes.isEmpty()) return ResponseEntity.notFound().build();

        return ResponseEntity.ok(toCandidateMap(votes));
    }

    /**
     * Returns party votes for the given municipality within an election.
     *
     * @param electionId       the election identifier (e.g. "TK2023")
     * @param municipalityName the municipality name
     * @return map of party name → total valid votes, or 404 if not found
     */
    @GetMapping("municipalities/{municipalityName}/votes")
    @Operation(summary = "Get party votes for a specific municipality")
    public ResponseEntity<Map<String, Long>> getPartyVotesByMunicipality(
            @PathVariable String electionId,
            @PathVariable String municipalityName) {
        if (!electionExists(electionId)) return ResponseEntity.notFound().build();

        List<Votes> votes = votesRepository.findPartyVotesByMunicipality(electionId, municipalityName);
        if (votes.isEmpty()) return ResponseEntity.notFound().build();

        return ResponseEntity.ok(toPartyMap(votes));
    }

    /**
     * Returns candidate votes for the given municipality within an election.
     *
     * @param electionId       the election identifier (e.g. "TK2023")
     * @param municipalityName the municipality name
     * @return map of candidate ID → total valid votes, or 404 if not found
     */
    @GetMapping("municipalities/{municipalityName}/candidate-votes")
    @Operation(summary = "Get candidate votes for a specific municipality")
    public ResponseEntity<Map<Long, Long>> getCandidateVotesByMunicipality(
            @PathVariable String electionId,
            @PathVariable String municipalityName) {
        if (!electionExists(electionId)) return ResponseEntity.notFound().build();

        List<Votes> votes = votesRepository.findCandidateVotesByMunicipality(electionId, municipalityName);
        if (votes.isEmpty()) return ResponseEntity.notFound().build();

        return ResponseEntity.ok(toCandidateMap(votes));
    }

    /**
     * Returns party votes for the given polling station within an election.
     *
     * @param electionId      the election identifier (e.g. "TK2023")
     * @param pollingStationId the polling station's numeric ID
     * @return map of party name → total valid votes, or 404 if not found
     */
    @GetMapping("pollingstations/{pollingStationId}/votes")
    @Operation(summary = "Get party votes for a specific polling station")
    public ResponseEntity<Map<String, Long>> getPartyVotesByPollingStation(
            @PathVariable String electionId,
            @PathVariable Long pollingStationId) {
        if (!electionExists(electionId)) return ResponseEntity.notFound().build();

        List<Votes> votes = votesRepository.findPartyVotesByPollingStation(electionId, pollingStationId);
        if (votes.isEmpty()) return ResponseEntity.notFound().build();

        return ResponseEntity.ok(toPartyMap(votes));
    }

    /**
     * Returns candidate votes for the given polling station within an election.
     *
     * @param electionId       the election identifier (e.g. "TK2023")
     * @param pollingStationId the polling station's numeric ID
     * @return map of candidate ID → total valid votes, or 404 if not found
     */
    @GetMapping("pollingstations/{pollingStationId}/candidate-votes")
    @Operation(summary = "Get candidate votes for a specific polling station")
    public ResponseEntity<Map<Long, Long>> getCandidateVotesByPollingStation(
            @PathVariable String electionId,
            @PathVariable Long pollingStationId) {
        if (!electionExists(electionId)) return ResponseEntity.notFound().build();

        List<Votes> votes = votesRepository.findCandidateVotesByPollingStation(electionId, pollingStationId);
        if (votes.isEmpty()) return ResponseEntity.notFound().build();

        return ResponseEntity.ok(toCandidateMap(votes));
    }
}
