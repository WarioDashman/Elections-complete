package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.PartyPositionDto;
import com.sem3_5.elections.model.Question;

import java.util.List;
import java.util.Map;

/**
 * Service interface defining voting guide business operations.
 */
public interface VotingGuideService {

    /**
     * Returns all voting guide questions (political statements).
     *
     * @return list of questions
     */
    List<Question> getQuestions();

    /**
     * Returns the positions of all parties for every voting guide question.
     *
     * @return list of party position DTOs
     */
    List<PartyPositionDto> getAllPartyPositions();

    /**
     * Calculates party match percentages based on the user's answers and optional weights.
     *
     * @param userAnswers map of question ID to the user's answer (e.g. "agree", "disagree", "neutral")
     * @param weights     map of question ID to weight multiplier (1 = normal, 2 = double weight)
     * @return list of party match results, ranked by match percentage descending
     */
    List<VotingGuideServiceImpl.PartyMatchResult> calculateMatches(Map<Long, String> userAnswers, Map<Long, Integer> weights);
}
