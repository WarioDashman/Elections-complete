package com.sem3_5.elections.service;

import com.sem3_5.elections.model.PartyPosition;
import com.sem3_5.elections.model.Question;
import com.sem3_5.elections.repository.PartyPositionRepository;
import com.sem3_5.elections.repository.QuestionRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class VotingGuideService {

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

    public List<PartyMatchResult> calculateMatches(Map<Long, String> answers) {
        List<PartyPosition> allPositions = partyPositionRepository.findAll();

        Map<String, int[]> scores = new HashMap<>(); // partyName -> [matches, total]

        for (PartyPosition pp : allPositions) {
            Long questionId = pp.getQuestion().getId();
            String userAnswer = answers.get(questionId);
            if (userAnswer == null || userAnswer.equalsIgnoreCase("SKIP")) {
                continue;
            }

            String partyName = pp.getPartyName();
            scores.computeIfAbsent(partyName, k -> new int[]{0, 0});

            scores.get(partyName)[1]++;
            boolean matches = (userAnswer.equalsIgnoreCase("AGREE") && pp.getPosition() == PartyPosition.Position.AGREE)
                    || (userAnswer.equalsIgnoreCase("DISAGREE") && pp.getPosition() == PartyPosition.Position.DISAGREE);
            if (matches) {
                scores.get(partyName)[0]++;
            }
        }

        return scores.entrySet().stream()
                .map(e -> {
                    int[] s = e.getValue();
                    double pct = s[1] == 0 ? 0.0 : (100.0 * s[0] / s[1]);
                    return new PartyMatchResult(e.getKey(), Math.round(pct * 10.0) / 10.0);
                })
                .sorted(Comparator.comparingDouble(PartyMatchResult::matchPercentage).reversed())
                .toList();
    }

    public record PartyMatchResult(String partyName, double matchPercentage) {}
}
