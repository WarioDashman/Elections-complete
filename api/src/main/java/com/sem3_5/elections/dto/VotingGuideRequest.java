package com.sem3_5.elections.dto;

import jakarta.validation.constraints.NotNull;
import java.util.Map;

/**
 * Request body for POST /voting-guide/results.
 * answers: map of questionId → "AGREE", "DISAGREE", or "SKIP"
 * weights: map of questionId → weight multiplier (1 = normal, 2 = important)
 */
/**
 * Request DTO for VotingGuide operations.
 */
public record VotingGuideRequest(
        @NotNull(message = "Antwoorden mogen niet leeg zijn")
        Map<Long, String> answers,

        @NotNull(message = "Gewichten mogen niet leeg zijn")
        Map<Long, Integer> weights
) {}
