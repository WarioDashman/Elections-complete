package com.sem3_5.elections.utils.xml.transformers;

import com.sem3_5.elections.model.Candidate;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.repository.CandidateRepository;
import com.sem3_5.elections.repository.ElectionRepository;
import com.sem3_5.elections.utils.xml.TagAndAttributeNames;
import com.sem3_5.elections.utils.xml.VotesTransformer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Transforms national-level vote data into the appropriate model classes.
 * Handles aggregated party votes and individual candidate vote totals
 * from the Totaaltelling XML file.
 */
public class DutchNationalVotesTransformer implements VotesTransformer, TagAndAttributeNames {
    private static final Logger log = LoggerFactory.getLogger(DutchNationalVotesTransformer.class);
    private final Election election;
    private final CandidateRepository candidateRepository;
    private final ElectionRepository electionRepository;

    // TotalVotes (aggregated) is processed before ReportingUnitVotes (non-aggregated).
    // ShortCodes are not yet set on candidates when aggregated data arrives, so we store
    // the votes here keyed by shortCode and apply them once we can match candidates.
    private final Map<String, Long> deferredNationalVotes = new HashMap<>();
    private final List<Candidate> pendingCandidates = new ArrayList<>();
    private Party currentParty;

    /**
     * Creates a new transformer for handling the votes at the national level. It expects an instance of
     * Election that can be used for storing the results.
     * @param election the election in which the votes wil be stored.
     * @param candidateRepository the repository used to persist candidate data.
     * @param electionRepository the repository used to persist national totals on the election.
     */
    public DutchNationalVotesTransformer(Election election, CandidateRepository candidateRepository, ElectionRepository electionRepository) {
        this.election = election;
        this.candidateRepository = candidateRepository;
        this.electionRepository = electionRepository;
    }

    @Override
    public void registerPartyVotes(boolean aggregated, Map<String, String> electionData) {
        // Track current party for both aggregated and non-aggregated so registerCandidateVotes
        // can look up candidates by party + list position when shortCode is not yet set.
        String partyName = electionData.get(REGISTERED_NAME);
        if (partyName != null) {
            try {
                currentParty = election.getParty(partyName);
            } catch (NoSuchElementException e) {
                log.warn("Party not found for national votes: {}", partyName);
                currentParty = null;
            }
        }

        if (!aggregated) return;

        String votesStr = electionData.get(VALID_VOTES);
        if (partyName == null || votesStr == null) return;

        Long votes = null;
        try {
            votes = parseLongOrNull(votesStr);
        } catch (NumberFormatException e) {
            log.warn("Invalid national votes: {}", votesStr);
        }

        // National party totals are derived from candidate.nationalVotes — no separate storage needed.
    }

    @Override
    public void registerCandidateVotes(boolean aggregated, Map<String, String> electionData) {
        String shortCode = electionData.get(CANDIDATE_IDENTIFIER_SHORT_CODE);
        String votesStr = electionData.get(VALID_VOTES);

        if (aggregated) {
            // TotalVotes: ShortCode is present but candidates don't have it set yet.
            // Store votes for later so we can apply them once shortCodes are set.
            if (shortCode != null && votesStr != null) {
                Long votes = parseLongOrNull(votesStr);
                if (votes != null) deferredNationalVotes.put(shortCode, votes);
            }
            return;
        }

        // ReportingUnitVotes: has both CandidateIdentifier Id and ShortCode.
        // Use this to set the shortCode on the candidate and apply deferred national votes.
        if (currentParty == null || shortCode == null) return;

        Long candidateId = parseLongOrNull(electionData.get(CANDIDATE_IDENTIFIER_ID));

        Candidate candidate = currentParty.getCandidateByListPosition(candidateId);
        if (candidate == null || candidate.getShortCode() != null) return; // already processed

        candidate.setShortCode(shortCode);

        Long nationalVotes = deferredNationalVotes.get(shortCode);
        if (nationalVotes != null) {
            candidate.setNationalVotes(nationalVotes);
        }

        pendingCandidates.add(candidate);
    }

    @Override
    public void registerMetadata(boolean aggregated, Map<String, String> electionData) {
        if (!aggregated) return;

        election.setNationalCast(parseLongOrNull(electionData.get(CAST)));
        election.setNationalTotalCounted(parseLongOrNull(electionData.get(TOTAL_COUNTED)));
        election.setNationalBlankVotes(parseLongOrNull(electionData.get(REJECTED_VOTES_BLANCO)));
        election.setNationalInvalidVotes(parseLongOrNull(electionData.get(REJECTED_VOTES_INVALID)));
        electionRepository.save(election);
    }

    @Override
    public void flush() {
        if (!pendingCandidates.isEmpty()) {
            candidateRepository.saveAll(pendingCandidates);
            pendingCandidates.clear();
        }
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
