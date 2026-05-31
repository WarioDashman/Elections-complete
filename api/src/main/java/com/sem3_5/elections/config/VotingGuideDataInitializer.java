package com.sem3_5.elections.config;

import com.sem3_5.elections.model.PartyPosition;
import com.sem3_5.elections.model.PartyPosition.Position;
import com.sem3_5.elections.model.Question;
import com.sem3_5.elections.repository.PartyPositionRepository;
import com.sem3_5.elections.repository.QuestionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seeds the voting guide with political questions and known party positions for TK2023.
 * Only inserts data when the database is empty to avoid duplicates on restart.
 * 
 * @author Monsif Lanjri Lahcinoui
 */
@Component
public class VotingGuideDataInitializer implements CommandLineRunner {

    private final QuestionRepository questionRepository;
    private final PartyPositionRepository partyPositionRepository;

    public VotingGuideDataInitializer(QuestionRepository questionRepository,
                                       PartyPositionRepository partyPositionRepository) {
        this.questionRepository = questionRepository;
        this.partyPositionRepository = partyPositionRepository;
    }

    @Override
    public void run(String... args) {
        if (questionRepository.count() > 0) {
            return;
        }

        List<Question> questions = questionRepository.saveAll(List.of(
                new Question(null, "Nederland moet significant meer asielzoekers opvangen.", "Migratie"),
                new Question(null, "De overheid moet zwaar investeren in duurzame energie.", "Klimaat"),
                new Question(null, "De AOW-leeftijd moet worden verlaagd naar 65 jaar.", "Sociale zekerheid"),
                new Question(null, "Openbaar vervoer moet gratis zijn voor iedereen.", "Mobiliteit"),
                new Question(null, "Boeren moeten verplicht worden hun stikstofuitstoot fors te verminderen.", "Milieu"),
                new Question(null, "Nederland moet Oekraïne meer militaire steun geven.", "Buitenlandbeleid"),
                new Question(null, "Het minimumloon moet fors omhoog.", "Economie"),
                new Question(null, "De overheid moet meer sociale huurwoningen bouwen.", "Wonen"),
                new Question(null, "Abortus moet vrij toegankelijk blijven.", "Ethiek"),
                new Question(null, "Nederland moet lid blijven van de Europese Unie.", "Europa")
        ));

        Question q1 = questions.get(0);
        Question q2 = questions.get(1);
        Question q3 = questions.get(2);
        Question q4 = questions.get(3);
        Question q5 = questions.get(4);
        Question q6 = questions.get(5);
        Question q7 = questions.get(6);
        Question q8 = questions.get(7);
        Question q9 = questions.get(8);
        Question q10 = questions.get(9);

        partyPositionRepository.saveAll(List.of(
                // VVD
                pos(q1, "VVD", Position.DISAGREE),
                pos(q2, "VVD", Position.NEUTRAL),
                pos(q3, "VVD", Position.DISAGREE),
                pos(q4, "VVD", Position.DISAGREE),
                pos(q5, "VVD", Position.NEUTRAL),
                pos(q6, "VVD", Position.AGREE),
                pos(q7, "VVD", Position.DISAGREE),
                pos(q8, "VVD", Position.NEUTRAL),
                pos(q9, "VVD", Position.AGREE),
                pos(q10, "VVD", Position.AGREE),

                // D66
                pos(q1, "D66", Position.AGREE),
                pos(q2, "D66", Position.AGREE),
                pos(q3, "D66", Position.DISAGREE),
                pos(q4, "D66", Position.NEUTRAL),
                pos(q5, "D66", Position.AGREE),
                pos(q6, "D66", Position.AGREE),
                pos(q7, "D66", Position.AGREE),
                pos(q8, "D66", Position.AGREE),
                pos(q9, "D66", Position.AGREE),
                pos(q10, "D66", Position.AGREE),

                // PVV
                pos(q1, "PVV", Position.DISAGREE),
                pos(q2, "PVV", Position.DISAGREE),
                pos(q3, "PVV", Position.AGREE),
                pos(q4, "PVV", Position.DISAGREE),
                pos(q5, "PVV", Position.DISAGREE),
                pos(q6, "PVV", Position.DISAGREE),
                pos(q7, "PVV", Position.AGREE),
                pos(q8, "PVV", Position.AGREE),
                pos(q9, "PVV", Position.NEUTRAL),
                pos(q10, "PVV", Position.DISAGREE),

                // CDA
                pos(q1, "CDA", Position.DISAGREE),
                pos(q2, "CDA", Position.AGREE),
                pos(q3, "CDA", Position.NEUTRAL),
                pos(q4, "CDA", Position.DISAGREE),
                pos(q5, "CDA", Position.DISAGREE),
                pos(q6, "CDA", Position.AGREE),
                pos(q7, "CDA", Position.NEUTRAL),
                pos(q8, "CDA", Position.AGREE),
                pos(q9, "CDA", Position.DISAGREE),
                pos(q10, "CDA", Position.AGREE),

                // SP
                pos(q1, "SP", Position.AGREE),
                pos(q2, "SP", Position.AGREE),
                pos(q3, "SP", Position.AGREE),
                pos(q4, "SP", Position.AGREE),
                pos(q5, "SP", Position.NEUTRAL),
                pos(q6, "SP", Position.DISAGREE),
                pos(q7, "SP", Position.AGREE),
                pos(q8, "SP", Position.AGREE),
                pos(q9, "SP", Position.AGREE),
                pos(q10, "SP", Position.NEUTRAL),

                // GroenLinks-PvdA
                pos(q1, "GroenLinks-PvdA", Position.AGREE),
                pos(q2, "GroenLinks-PvdA", Position.AGREE),
                pos(q3, "GroenLinks-PvdA", Position.AGREE),
                pos(q4, "GroenLinks-PvdA", Position.AGREE),
                pos(q5, "GroenLinks-PvdA", Position.AGREE),
                pos(q6, "GroenLinks-PvdA", Position.AGREE),
                pos(q7, "GroenLinks-PvdA", Position.AGREE),
                pos(q8, "GroenLinks-PvdA", Position.AGREE),
                pos(q9, "GroenLinks-PvdA", Position.AGREE),
                pos(q10, "GroenLinks-PvdA", Position.AGREE),

                // ChristenUnie
                pos(q1, "ChristenUnie", Position.NEUTRAL),
                pos(q2, "ChristenUnie", Position.AGREE),
                pos(q3, "ChristenUnie", Position.DISAGREE),
                pos(q4, "ChristenUnie", Position.NEUTRAL),
                pos(q5, "ChristenUnie", Position.NEUTRAL),
                pos(q6, "ChristenUnie", Position.AGREE),
                pos(q7, "ChristenUnie", Position.AGREE),
                pos(q8, "ChristenUnie", Position.AGREE),
                pos(q9, "ChristenUnie", Position.DISAGREE),
                pos(q10, "ChristenUnie", Position.AGREE),

                // Partij voor de Dieren
                pos(q1, "Partij voor de Dieren", Position.AGREE),
                pos(q2, "Partij voor de Dieren", Position.AGREE),
                pos(q3, "Partij voor de Dieren", Position.AGREE),
                pos(q4, "Partij voor de Dieren", Position.AGREE),
                pos(q5, "Partij voor de Dieren", Position.AGREE),
                pos(q6, "Partij voor de Dieren", Position.DISAGREE),
                pos(q7, "Partij voor de Dieren", Position.AGREE),
                pos(q8, "Partij voor de Dieren", Position.AGREE),
                pos(q9, "Partij voor de Dieren", Position.AGREE),
                pos(q10, "Partij voor de Dieren", Position.NEUTRAL),

                // BBB
                pos(q1, "BBB", Position.DISAGREE),
                pos(q2, "BBB", Position.DISAGREE),
                pos(q3, "BBB", Position.AGREE),
                pos(q4, "BBB", Position.DISAGREE),
                pos(q5, "BBB", Position.DISAGREE),
                pos(q6, "BBB", Position.NEUTRAL),
                pos(q7, "BBB", Position.NEUTRAL),
                pos(q8, "BBB", Position.NEUTRAL),
                pos(q9, "BBB", Position.NEUTRAL),
                pos(q10, "BBB", Position.NEUTRAL),

                // NSC
                pos(q1, "NSC", Position.DISAGREE),
                pos(q2, "NSC", Position.AGREE),
                pos(q3, "NSC", Position.NEUTRAL),
                pos(q4, "NSC", Position.DISAGREE),
                pos(q5, "NSC", Position.NEUTRAL),
                pos(q6, "NSC", Position.AGREE),
                pos(q7, "NSC", Position.AGREE),
                pos(q8, "NSC", Position.AGREE),
                pos(q9, "NSC", Position.NEUTRAL),
                pos(q10, "NSC", Position.AGREE)
        ));
    }

    private PartyPosition pos(Question question, String partyName, Position position) {
        // party FK is null here because election data may not be loaded yet at seed time;
        // partyName is kept as a denormalized fallback for the VotingGuide logic.
        return new PartyPosition(null, question, null, partyName, position);
    }
}
