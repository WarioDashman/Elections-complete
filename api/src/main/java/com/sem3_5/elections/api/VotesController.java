package com.sem3_5.elections.api;

import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Votes;
import com.sem3_5.elections.repository.VotesRepository;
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

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("elections/{electionId}/votes")
@Tag(name = "Votes", description = "Endpoints for retrieving vote results per election")
public class VotesController {

    private final DutchElectionService electionService;
    private final VotesRepository votesRepository;

    // ── Helpers ────────────────────────────────────────────────────────────────

    private boolean electionExists(String electionId) {
        return electionService.getElection(electionId) != null;
    }

    private Map<String, Long> toPartyMap(List<Votes> votes) {
        return votes.stream().collect(
                Collectors.toMap(v -> v.getParty().getName(), Votes::getValidVotes, Long::sum));
    }

    private Map<Long, Long> toCandidateMap(List<Votes> votes) {
        return votes.stream().collect(
                Collectors.toMap(v -> v.getCandidate().getId(), Votes::getValidVotes, Long::sum));
    }

    // ── Party votes — all constituencies ──────────────────────────────────────

    @GetMapping("votes")
    @Operation(summary = "Get all party votes grouped by constituency")
    public ResponseEntity<Map<String, Map<String, Long>>> getAllVotes(@PathVariable String electionId) {
        if (!electionExists(electionId)) return ResponseEntity.notFound().build();

        Map<String, Map<String, Long>> result = votesRepository.findAllPartyVotesByElection(electionId)
                .stream()
                .collect(Collectors.groupingBy(
                        v -> v.getConstituency().getName(),
                        Collectors.toMap(v -> v.getParty().getName(), Votes::getValidVotes, Long::sum)));

        return ResponseEntity.ok(result);
    }

    // ── Party votes — per constituency ────────────────────────────────────────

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

    // ── Candidate votes — per constituency ────────────────────────────────────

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

    // ── Party votes — per municipality ────────────────────────────────────────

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

    // ── Candidate votes — per municipality ────────────────────────────────────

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

    // ── Party votes — per polling station ────────────────────────────────────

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

    // ── Candidate votes — per polling station ─────────────────────────────────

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
