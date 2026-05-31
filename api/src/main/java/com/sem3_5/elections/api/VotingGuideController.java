package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.PartyPositionDto;
import com.sem3_5.elections.dto.VotingGuideRequest;
import com.sem3_5.elections.model.Question;
import com.sem3_5.elections.service.VotingGuideService;
import com.sem3_5.elections.service.VotingGuideServiceImpl.PartyMatchResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Handles requests for the voting guide feature, where users can answer political
 * statements and receive a ranked list of parties that match their views.
 * 
 * @author Monsif Lanjri Lahcinoui
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("voting-guide")
@Tag(name = "Voting Guide", description = "Endpoints for the voting guide statements and party match results")
public class VotingGuideController {

    private final VotingGuideService votingGuideService;

    /**
     * Returns all political statements used as questions in the voting guide.
     *
     * @return list of all {@link Question} entities
     */
    @GetMapping("questions")
    @Operation(summary = "Get all voting guide questions")
    public List<Question> getQuestions() {
        return votingGuideService.getQuestions();
    }

    /**
     * Returns all party positions so the frontend can render a per-question breakdown.
     *
     * @return list of {@link PartyPositionDto} objects, one per party-question combination
     */
    @GetMapping("party-positions")
    @Operation(summary = "Get all party positions for every question")
    public List<PartyPositionDto> getPartyPositions() {
        return votingGuideService.getAllPartyPositions();
    }

    /**
     * Accepts the user's answers and optional per-question weights, then returns parties
     * ranked by how closely they match the user's views.
     *
     * @param request the voting guide submission containing answers (map of questionId →
     *                answer value) and optional weights (map of questionId → multiplier,
     *                where 1 = normal weight and 2 = double/important weight)
     * @return ordered list of party match results, highest match percentage first
     */
    @PostMapping("results")
    @Operation(summary = "Submit answers and get ranked party match results")
    public ResponseEntity<List<PartyMatchResult>> getResults(@Valid @RequestBody VotingGuideRequest request) {
        return ResponseEntity.ok(votingGuideService.calculateMatches(
                request.answers() != null ? request.answers() : Map.of(),
                request.weights()
        ));
    }
}
