package com.sem3_5.elections.utils.xml.transformers;

import com.sem3_5.elections.model.Constituency;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.repository.ConstituencyRepository;
import com.sem3_5.elections.utils.xml.DefinitionTransformer;
import com.sem3_5.elections.utils.xml.TagAndAttributeNames;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Transforms election structure data into the appropriate model classes.
 * Handles the election metadata, region hierarchy (constituencies), and registered parties
 * from the Verkiezingsdefinitie XML file.
 */
public class DutchDefinitionTransformer implements DefinitionTransformer, TagAndAttributeNames {
    private final Election election;
    private final ConstituencyRepository constituencyRepository;

    /**
     * Creates a new transformer for handling the structure of the constituencies, municipalities and the parties.
     * @param election the election in which the data will be stored.
     * @param constituencyRepository the repository used to persist constituency data.
     */
    public DutchDefinitionTransformer(Election election, ConstituencyRepository constituencyRepository) {
        this.election = election;
        this.constituencyRepository = constituencyRepository;
    }

    @Override
    public void registerElection(Map<String, String> electionData) {
        if (election.getElectionDate() == null) {
            election.setName(electionData.get(ELECTION_NAME));
            election.setElectionDate(LocalDate.parse(electionData.get(ELECTION_DATE), DateTimeFormatter.ISO_LOCAL_DATE));
        }
    }

    @Override
    public void registerRegion(Map<String, String> electionData) {
        String category = electionData.get(REGION_REGION_CATEGORY);
        if (!"KIESKRING".equals(category)) return;

        String contestId = electionData.get(REGION_REGION_NUMBER);
        if (contestId == null) return;

        if (constituencyRepository.findByElectionIdAndContestId(election.getId(), contestId).isPresent()) return;

        Constituency constituency = new Constituency();
        constituency.setContestId(contestId);
        constituency.setElectionId(election.getId());
        constituency.setName(electionData.get(REGION_NAME));
        constituencyRepository.save(constituency);
    }

    @Override
    public void registerParty(Map<String, String> electionData) {
        Party party = new Party();
        party.setId(electionData.get(REGISTERED_APPELLATION));
        party.setName(electionData.get(REGISTERED_APPELLATION));
        party.setElectionId(election.getId());
        election.addParty(party);
    }
}
