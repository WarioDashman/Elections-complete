package com.sem3_5.elections.utils.xml.transformers;

import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.utils.xml.DefinitionTransformer;
import com.sem3_5.elections.utils.xml.TagAndAttributeNames;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Just prints to content of electionData to the standard output.>br/>
 * <b>This class needs heavy modification!</b>
 */
public class DutchDefinitionTransformer implements DefinitionTransformer, TagAndAttributeNames {
    private final Election election;

    /**
     * Creates a new transformer for handling the structure of the constituencies, municipalities and the parties.
     * It expects an instance of Election that can be used for storing the results.
     * @param election the election in which the votes wil be stored.
     */
    public DutchDefinitionTransformer(Election election) {
        this.election = election;
    }

    @Override
    public void registerElection(Map<String, String> electionData) {
        // This method is called many times, and we only want to add the information when it is missing, e.a.
        // only when started processing the XML files.
        if (election.getElectionDate() == null) {
            election.setId(electionData.get(ELECTION_IDENTIFIER_ID));
            election.setName(electionData.get(ELECTION_NAME));
            election.setElectionDate(LocalDate.parse(electionData.get(ELECTION_DATE), DateTimeFormatter.ISO_LOCAL_DATE));
        }
    }

    @Override
    public void registerRegion(Map<String, String> electionData) {
        System.out.println("Committee: " + electionData);
    }

    @Override
    public void registerParty(Map<String, String> electionData) {
        System.out.println("Party: " + electionData);

        Party party = new Party();
        party.setId(electionData.get(REGISTERED_APPELLATION));
        party.setName(electionData.get(REGISTERED_APPELLATION));
        party.setElectionId(election.getId());
        election.addParty(party);
    }
}
