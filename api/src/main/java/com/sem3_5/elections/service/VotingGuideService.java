package com.sem3_5.elections.service;

import com.sem3_5.elections.model.PartyPosition;
import com.sem3_5.elections.model.Question;
import com.sem3_5.elections.repository.PartyPositionRepository;
import com.sem3_5.elections.repository.QuestionRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class VotingGuideService {

    public record PartyMatchResult(String partyName, int matchPercentage) {}

    private final QuestionRepository questionRepository;
    private final PartyPositionRepository partyPositionRepository;

    public VotingGuideService(QuestionRepository questionRepository,
                               PartyPositionRepository partyPositionRepository) {
        this.questionRepository = questionRepository;
        this.partyPositionRepository = partyPositionRepository;
    }

    public List<Question> getQuestions() {
        return questionRepository.findAll();
    }

    /**
     * Calculates how well each party matches the user's answers.
     *
     * @param userAnswers map of questionId → "AGREE", "DISAGREE", or "SKIP"
     * @return list of party match results sorted by match percentage descending
     */
    public List<PartyMatchResult> calculateMatches(Map<Long, String> userAnswers) {
        List<PartyPosition> allPositions = partyPositionRepository.findAll();

        // Group positions by party name
        Map<String, List<PartyPosition>> positionsByParty = new HashMap<>();
        for (PartyPosition position : allPositions) {
            positionsByParty.computeIfAbsent(position.getPartyName(), k -> new ArrayList<>())
                    .add(position);
        }

        // Count how many questions the user answered (not skipped)
        long answeredCount = userAnswers.values().stream()
                .filter(answer -> !answer.equals("SKIP"))
                .count();

        if (answeredCount == 0) {
            return List.of();
        }

        List<PartyMatchResult> results = new ArrayList<>();

        for (Map.Entry<String, List<PartyPosition>> entry : positionsByParty.entrySet()) {
            String partyName = entry.getKey();
            List<PartyPosition> positions = entry.getValue();

            double matchPoints = 0;

            for (PartyPosition partyPosition : positions) {
                String userAnswer = userAnswers.get(partyPosition.getQuestion().getId());
                if (userAnswer == null || userAnswer.equals("SKIP")) {
                    continue;
                }

                PartyPosition.Position partyStance = partyPosition.getPosition();

                if (partyStance == PartyPosition.Position.NEUTRAL) {
                    matchPoints += 0.5;
                } else if (userAnswer.equals(partyStance.name())) {
                    matchPoints += 1.0;
                }
            }

            int matchPercentage = (int) Math.round((matchPoints / answeredCount) * 100);
            results.add(new PartyMatchResult(partyName, matchPercentage));
        }

        results.sort(Comparator.comparingInt(PartyMatchResult::matchPercentage).reversed());
        return results;
    }
}
