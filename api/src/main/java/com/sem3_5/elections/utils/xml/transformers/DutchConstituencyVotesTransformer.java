package com.sem3_5.elections.utils.xml.transformers;

import com.sem3_5.elections.model.Constituency;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.repository.ConstituencyRepository;
import com.sem3_5.elections.utils.xml.TagAndAttributeNames;
import com.sem3_5.elections.utils.xml.VotesTransformer;

import java.util.Map;

/**
 * Transforms constituency-level vote data into the appropriate model classes.
 * Handles aggregated party votes and constituency metadata (cast, counted, rejected votes)
 * from the Telling_kieskring XML files.
 */
public class DutchConstituencyVotesTransformer implements VotesTransformer, TagAndAttributeNames {
    private final Election election;
    private final ConstituencyRepository constituencyRepository;

    /**
     * Creates a new transformer for handling the votes at the constituency level. It expects an instance of
     * Election that can be used for storing the results.
     * @param election the election in which the votes wil be stored.
     * @param constituencyRepository the repository used to persist constituency data.
     */
    public DutchConstituencyVotesTransformer(Election election, ConstituencyRepository constituencyRepository) {
        this.election = election;
        this.constituencyRepository = constituencyRepository;
    }

    @Override
    public void registerPartyVotes(boolean aggregated, Map<String, String> electionData) {
        if (!aggregated) return;

        String constituency = electionData.get(CONTEST_NAME);
        String party = electionData.get(REGISTERED_NAME);
        String votesStr = electionData.get(VALID_VOTES);

        if (constituency == null || party == null || votesStr == null) return;

        int votes = 0;
        try {
            votes = Integer.parseInt(votesStr);
        } catch (NumberFormatException e) {
            System.err.println("Invalid votes: " + votesStr);
        }

        election.addConstituencyVotes(constituency, party, votes);
    }

    @Override
    public void registerCandidateVotes(boolean aggregated, Map<String, String> electionData) {
        // Candidate votes at constituency level are not stored at this time
    }

    @Override
    public void registerMetadata(boolean aggregated, Map<String, String> electionData) {
        if (!aggregated) return;

        String contestId = electionData.get(CONTEST_IDENTIFIER_ID);
        Constituency constituency = constituencyRepository
                .findByElectionIdAndContestId(election.getId(), contestId)
                .orElseGet(() -> {
                    Constituency c = new Constituency();
                    c.setContestId(contestId);
                    c.setElectionId(election.getId());
                    c.setName(electionData.get(CONTEST_NAME));
                    return c;
                });

        constituency.setCast(parseIntOrNull(electionData.get(CAST)));
        constituency.setTotalCounted(parseIntOrNull(electionData.get(TOTAL_COUNTED)));
        constituency.setInvalidVotes(parseIntOrNull(electionData.get(REJECTED_VOTES_INVALID)));
        constituency.setBlankVotes(parseIntOrNull(electionData.get(REJECTED_VOTES_BLANCO)));

        constituencyRepository.save(constituency);
    }

    private Integer parseIntOrNull(String value) {
        if (value == null) return null;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
