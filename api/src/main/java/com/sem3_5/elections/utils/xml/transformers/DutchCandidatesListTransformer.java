package com.sem3_5.elections.utils.xml.transformers;

import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.utils.xml.CandidatesListTransformer;

import java.util.Map;

/**
 * Just prints to content of electionData to the standard output.>br/>
 * <b>This class needs heavy modification!</b>
 */
public class DutchCandidatesListTransformer implements CandidatesListTransformer {
    private final Election election;

    /**
     * Creates a new transformer for handling the candidate lists. It expects an instance of Election that can
     * be used for storing the candidates lists.
     * @param election the election in which the candidate lists wil be stored.
     */
    public DutchCandidatesListTransformer(Election election) {
        this.election = election;
    }

    @Override
    public void registerParty(Map<String, String> electionData) {
        System.out.println("Registering party: " + electionData);
    }

    @Override
    public void registerCandidate(Map<String, String> electionData) {
        System.out.println("Registering candidate: " + electionData);
    }
}
