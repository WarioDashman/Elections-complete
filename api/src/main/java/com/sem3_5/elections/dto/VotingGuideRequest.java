package com.sem3_5.elections.dto;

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
        Map<Long, String> answers,
        Map<Long, Integer> weights
) {}
