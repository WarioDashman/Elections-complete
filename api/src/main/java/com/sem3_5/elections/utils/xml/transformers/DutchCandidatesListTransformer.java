package com.sem3_5.elections.utils.xml.transformers;

import com.sem3_5.elections.model.Candidate;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.utils.xml.CandidatesListTransformer;

import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Just prints to content of electionData to the standard output.>br/>
 * <b>This class needs heavy modification!</b>
 */
public class DutchCandidatesListTransformer implements CandidatesListTransformer {
    private final Election election;
    private Party currentParty;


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


        String partyName = electionData.get("RegisteredName");

        try {
            currentParty = election.getParty(partyName);
        } catch (NoSuchElementException e) {
            currentParty = new Party();
            currentParty.setId(partyName);
            currentParty.setName(partyName);
            currentParty.setElectionId(election.getId());

            election.addParty(currentParty);
        }




    }

    @Override
    public void registerCandidate(Map<String, String> electionData) {
        System.out.println("Registering candidate: " + electionData);

        String firstName = electionData.get("FirstName");
        String lastName = electionData.get("LastName");
        String candidateIdStr = electionData.get("CandidateIdentifier-Id");

        Long candidateId = Long.parseLong(candidateIdStr);
        Candidate candidate = new Candidate(candidateId, currentParty.getId(), firstName, lastName, false, 0);
        currentParty.addCandidate(candidate);


    }
}


