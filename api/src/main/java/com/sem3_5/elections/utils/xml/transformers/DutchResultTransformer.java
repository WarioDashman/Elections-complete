package com.sem3_5.elections.utils.xml.transformers;
import com.sem3_5.elections.model.Candidate;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.repository.CandidateRepository;
import com.sem3_5.elections.repository.PartyRepository;
import com.sem3_5.elections.utils.xml.VotesTransformer;
import com.sem3_5.elections.utils.xml.TagAndAttributeNames;

import java.util.Map;
import java.util.NoSuchElementException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Transforms election result data into the appropriate model classes.
 * Handles elected status and ranking for parties and candidates
 * from the Resultaat XML file.
 */
public class DutchResultTransformer implements VotesTransformer, TagAndAttributeNames {
    private static final Logger log = LoggerFactory.getLogger(DutchResultTransformer.class);
    private final Election election;
    private final PartyRepository partyRepository;
    private final CandidateRepository candidateRepository;

    /**
     * Creates a new transformer for handling the votes at the results. It expects an instance of
     * Election that can be used for storing the results. The results contain either which party has candidates who
     * have been elected or the candidates who are elected.
     * @param election the election in which the votes wil be stored.
     * @param partyRepository the repository used to persist party data.
     * @param candidateRepository the repository used to persist candidate data.
     */
    public DutchResultTransformer(Election election, PartyRepository partyRepository, CandidateRepository candidateRepository) {
        this.election = election;
        this.partyRepository = partyRepository;
        this.candidateRepository = candidateRepository;
    }

    private Party lookupParty(Map<String, String> electionData) {
        Long affiliationId = parseLongOrNull(electionData.get(AFFILIATION_IDENTIFIER_ID));
        if (affiliationId != null) {
            final Long aid = affiliationId;
            Party p = election.getParties().stream()
                    .filter(party -> aid.equals(party.getAffiliationId()))
                    .findFirst().orElse(null);
            if (p != null) return p;
        }
        String name = electionData.get(REGISTERED_NAME);
        return election.getParties().stream()
                .filter(p -> name != null && name.equals(p.getName()))
                .findFirst()
                .orElseThrow(NoSuchElementException::new);
    }

    @Override
    public void registerPartyVotes(boolean aggregated, Map<String, String> electionData) {
        Party party;
        try {
            party = lookupParty(electionData);
        } catch (NoSuchElementException e) {
            return;
        }

        String elected = electionData.get(ELECTED);
        party.setElected("yes".equalsIgnoreCase(elected));
        partyRepository.save(party); // save updated elected status to the database
    }

    @Override
    public void registerCandidateVotes(boolean aggregated, Map<String, String> electionData) {
        String firstName = electionData.get(FIRST_NAME);
        String lastName = electionData.get(LAST_NAME);

        String normalizedFirst = normalizeString(firstName != null ? firstName.trim() : null);
        String normalizedLast  = normalizeString(lastName  != null ? lastName.trim()  : null);
        Candidate candidate = election.getParties().stream()
                .flatMap(p -> p.getCandidates().stream())
                .filter(c -> normalizeString(c.getFirstName()).equalsIgnoreCase(normalizedFirst)
                          && normalizeString(c.getLastName()).equalsIgnoreCase(normalizedLast))
                .findFirst()
                .orElse(null);

        if (candidate == null) {
            log.warn("Candidate not found: " + firstName + " " + lastName);
            return;
        }

        String elected = electionData.get(ELECTED);
        String ranking = electionData.get(RANKING);
        String shortCode = electionData.get(CANDIDATE_IDENTIFIER_SHORT_CODE);

        candidate.setElected("yes".equalsIgnoreCase(elected));

        if (ranking != null && !ranking.isEmpty()) {
            candidate.setRanking(parseLongOrNull(ranking));
        }

        // Set shortCode here as a fallback in case the national votes transformer didn't reach this candidate
        if (shortCode != null && candidate.getShortCode() == null) {
            candidate.setShortCode(shortCode);
        }

        candidateRepository.save(candidate);
    }

    @Override
    public void registerMetadata(boolean aggregated, Map<String, String> electionData) {
        // No implementation needed for result metadata
    }

    private static String normalizeString(String input) {
        if (input == null) return "";
        String normalized = java.text.Normalizer.normalize(input, java.text.Normalizer.Form.NFD);
        normalized = normalized.replaceAll("\\p{M}", "");
        normalized = normalized.replaceAll("[^\\p{IsAlphabetic}]", "");
        return normalized.toLowerCase().trim();
    }

    private Long parseLongOrNull(String value) {
        if (value == null) return null;
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

