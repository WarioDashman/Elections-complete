package com.sem3_5.elections.utils.xml.transformers;

import com.sem3_5.elections.model.Candidate;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.repository.CandidateRepository;
import com.sem3_5.elections.utils.xml.TagAndAttributeNames;
import com.sem3_5.elections.utils.xml.VotesTransformer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * Transforms national-level vote data into the appropriate model classes.
 * Handles aggregated party votes and individual candidate vote totals
 * from the Totaaltelling XML file.
 */
public class DutchNationalVotesTransformer implements VotesTransformer, TagAndAttributeNames {
    private static final Logger log = LoggerFactory.getLogger(DutchNationalVotesTransformer.class);
    private final Election election;
    private final CandidateRepository candidateRepository;

    /**
     * Creates a new transformer for handling the votes at the national level. It expects an instance of
     * Election that can be used for storing the results.
     * @param election the election in which the votes wil be stored.
     * @param candidateRepository the repository used to persist candidate data.
     */
    public DutchNationalVotesTransformer(Election election, CandidateRepository candidateRepository) {
        this.election = election;
        this.candidateRepository = candidateRepository;
    }

    @Override
    public void registerPartyVotes(boolean aggregated, Map<String, String> electionData) {
        if (!aggregated) return;

        String party = electionData.get(REGISTERED_NAME);
        String votesStr = electionData.get(VALID_VOTES);

        if (party == null || votesStr == null) return;

        int votes = 0;
        try {
            votes = Integer.parseInt(votesStr);
        } catch (NumberFormatException e) {
            log.warn("Invalid national votes: {}", votesStr);
        }

        election.addConstituencyVotes("national", party, votes);
    }

    @Override
    public void registerCandidateVotes(boolean aggregated, Map<String, String> electionData) {
        if (!aggregated) return;

        String shortCode = electionData.get(CANDIDATE_IDENTIFIER_SHORT_CODE);
        String votesStr = electionData.get(VALID_VOTES);
        if (shortCode == null || votesStr == null) return;

        Candidate candidate = election.getCandidateByShortCode(shortCode);
        if (candidate == null) return;

        try {
            candidate.setNationalVotes(Integer.parseInt(votesStr));
            candidateRepository.save(candidate); // save updated votes to the database
        } catch (NumberFormatException e) {
            log.warn("Invalid national candidate votes for {}: {}", shortCode, votesStr);
        }
    }

    @Override
    public void registerMetadata(boolean aggregated, Map<String, String> electionData) {
        // National metadata (Cast, TotalCounted, etc.) is not stored at this time
    }
}
