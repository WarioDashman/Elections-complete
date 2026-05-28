package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.PartyPositionDto;
import com.sem3_5.elections.model.Question;

import java.util.List;
import java.util.Map;

/**
 * Service interface defining voting guide business operations.
 */
public interface VotingGuideService {
    List<Question> getQuestions();
    List<PartyPositionDto> getAllPartyPositions();
    List<VotingGuideServiceImpl.PartyMatchResult> calculateMatches(Map<Long, String> userAnswers, Map<Long, Integer> weights);
}
