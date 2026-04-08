package com.sem3_5.elections.utils.xml.transformers;
import com.sem3_5.elections.model.Candidate;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.utils.xml.VotesTransformer;
import com.sem3_5.elections.utils.xml.TagAndAttributeNames;

import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Transforms election result data into the appropriate model classes.
 * Handles elected status and ranking for parties and candidates
 * from the Resultaat XML file.
 */
public class DutchResultTransformer implements VotesTransformer, TagAndAttributeNames {
    private final Election election;

    /**
     * Creates a new transformer for handling the votes at the results. It expects an instance of
     * Election that can be used for storing the results. The results contain either which party has candidates who
     * have been elected or the candidates who are elected.
     * @param election the election in which the votes wil be stored.
     */
    public DutchResultTransformer(Election election) {
        this.election = election;
    }

    @Override
    public void registerPartyVotes(boolean aggregated, Map<String, String> electionData) {
        Party party;
        try {
            party = election.getParty(electionData.get(REGISTERED_NAME));
        } catch (NoSuchElementException e) {
            return;
        }

        String elected = electionData.get(ELECTED);
        party.setElected("yes".equalsIgnoreCase(elected));
    }

    @Override
    public void registerCandidateVotes(boolean aggregated, Map<String, String> electionData) {
        String firstName = electionData.get(FIRST_NAME);
        String lastName = electionData.get(LAST_NAME);

        Candidate candidate = election.getCandidateByFirstNameAndLastName(
            firstName != null ? firstName.trim() : null,
            lastName != null ? lastName.trim() : null
        );

        if (candidate == null) {
            // System.out.println("Candidate NOT FOUND: " + firstName + " " + lastName);
            return;
        }

        String elected = electionData.get(ELECTED);
        String ranking = electionData.get(RANKING);

        candidate.setElected("yes".equalsIgnoreCase(elected));

        if (ranking != null && !ranking.isEmpty()) {
            candidate.setRanking(Integer.parseInt(ranking));
        }
    }

    @Override
    public void registerMetadata(boolean aggregated, Map<String, String> electionData) {
        // No implementation needed for result metadata
    }
}

