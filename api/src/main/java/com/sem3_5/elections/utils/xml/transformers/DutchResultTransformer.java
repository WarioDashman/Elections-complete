package com.sem3_5.elections.utils.xml.transformers;
import com.sem3_5.elections.model.Candidate;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.utils.xml.VotesTransformer;
import com.sem3_5.elections.utils.xml.TagAndAttributeNames;

import java.util.Map;

/**
 * Just prints to content of electionData to the standard output.>br/>
 * <b>This class needs heavy modification!</b>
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
        Party party = election.getParty(electionData.get(REGISTERED_NAME));

        if (party == null) {
            // System.out.println("Party NOT FOUND: " + electionData.get(REGISTERED_NAME));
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
        throw new IllegalStateException("There is no implementation on purpose.");
    }
}

