package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.PartyPositionDto;
import com.sem3_5.elections.model.PartyPosition;
import com.sem3_5.elections.model.Question;
import com.sem3_5.elections.repository.PartyPositionRepository;
import com.sem3_5.elections.repository.QuestionRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementation of {@link VotingGuideService} providing voting guide match calculation logic.
 */
/**
 * Implementation of {@link VotingGuideService} providing VotingGuide business logic.
 */
@Service
@RequiredArgsConstructor
public class VotingGuideServiceImpl implements VotingGuideService {

    public record PartyMatchResult(String partyName, int matchPercentage) {}

    private final QuestionRepository questionRepository;
    private final PartyPositionRepository partyPositionRepository;

    public List<Question> getQuestions() {
        return questionRepository.findAll();
    }

    /** Returns all party positions so the frontend can show a per-question breakdown. */
    public List<PartyPositionDto> getAllPartyPositions() {
        return partyPositionRepository.findAll().stream()
                .map(p -> new PartyPositionDto(
                        p.getQuestion().getId(),
                        p.getParty() != null ? p.getParty().getName() : p.getPartyName(),
                        p.getPosition().name()))
                .toList();
    }

    /**
     * Calculates how well each party matches the user's answers.
     *
     * @param userAnswers map of questionId → "AGREE", "DISAGREE", or "SKIP"
     * @param weights     map of questionId → weight multiplier (1 = normal, 2 = important)
     * @return list of party match results sorted by match percentage descending
     */
    public List<PartyMatchResult> calculateMatches(Map<Long, String> userAnswers, Map<Long, Integer> weights) {
        List<PartyPosition> allPositions = partyPositionRepository.findAll();

        // Group positions by party name
        Map<String, List<PartyPosition>> positionsByParty = new HashMap<>();
        for (PartyPosition position : allPositions) {
            String name = position.getParty() != null ? position.getParty().getName() : position.getPartyName();
            positionsByParty.computeIfAbsent(name, k -> new ArrayList<>())
                    .add(position);
        }

        // Sum of weights for answered (non-skipped) questions
        double totalWeight = userAnswers.entrySet().stream()
                .filter(e -> !e.getValue().equals("SKIP"))
                .mapToInt(e -> weights != null ? weights.getOrDefault(e.getKey(), 1) : 1)
                .sum();

        if (totalWeight == 0) {
            return List.of();
        }

        List<PartyMatchResult> results = new ArrayList<>();

        for (Map.Entry<String, List<PartyPosition>> entry : positionsByParty.entrySet()) {
            String partyName = entry.getKey();
            List<PartyPosition> positions = entry.getValue();

            double matchPoints = 0;

            for (PartyPosition partyPosition : positions) {
                Long qId = partyPosition.getQuestion().getId();
                String userAnswer = userAnswers.get(qId);
                if (userAnswer == null || userAnswer.equals("SKIP")) {
                    continue;
                }

                int weight = (weights != null) ? weights.getOrDefault(qId, 1) : 1;
                PartyPosition.Position partyStance = partyPosition.getPosition();

                if (partyStance == PartyPosition.Position.NEUTRAL) {
                    matchPoints += 0.5 * weight;
                } else if (userAnswer.equals(partyStance.name())) {
                    matchPoints += 1.0 * weight;
                }
            }

            int matchPercentage = (int) Math.round((matchPoints / totalWeight) * 100);
            results.add(new PartyMatchResult(partyName, matchPercentage));
        }

        results.sort(Comparator.comparingInt(PartyMatchResult::matchPercentage).reversed());
        return results;
    }
}
