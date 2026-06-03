package com.sem3_5.elections.utils.xml.transformers;

import com.sem3_5.elections.model.Constituency;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.repository.ConstituencyRepository;
import com.sem3_5.elections.repository.ElectionRepository;
import com.sem3_5.elections.repository.PartyRepository;
import com.sem3_5.elections.utils.xml.DefinitionTransformer;
import com.sem3_5.elections.utils.xml.TagAndAttributeNames;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Transforms election structure data into the appropriate model classes.
 * Handles the election metadata, region hierarchy (constituencies), and registered parties
 * from the Verkiezingsdefinitie XML file.
 */
public class DutchDefinitionTransformer implements DefinitionTransformer, TagAndAttributeNames {
    private static final Logger log = LoggerFactory.getLogger(DutchDefinitionTransformer.class);
    private final Election election;
    private final ConstituencyRepository constituencyRepository;
    private final ElectionRepository electionRepository;
    private final PartyRepository partyRepository;

    /**
     * Creates a new transformer for handling the structure of the constituencies, municipalities and the parties.
     * @param election the election in which the data will be stored.
     * @param constituencyRepository the repository used to persist constituency data.
     * @param electionRepository the repository used to persist the election itself.
     * @param partyRepository the repository used to persist party data.
     */
    public DutchDefinitionTransformer(Election election, ConstituencyRepository constituencyRepository, ElectionRepository electionRepository, PartyRepository partyRepository) {
        this.election = election;
        this.constituencyRepository = constituencyRepository;
        this.electionRepository = electionRepository;
        this.partyRepository = partyRepository;
    }

    @Override
    public void registerElection(Map<String, String> electionData) {
        if (election.getElectionDate() == null) {
            election.setName(electionData.get(ELECTION_NAME));
            election.setElectionDate(LocalDate.parse(electionData.get(ELECTION_DATE), DateTimeFormatter.ISO_LOCAL_DATE));
            election.setElectionCategory(electionData.get(ELECTION_CATEGORY)); // e.g. "TK"
            electionRepository.save(election); // save the election to the database
        }
    }

    @Override
    public void registerRegion(Map<String, String> electionData) {
        // NumberOfSeats and PreferenceThreshold appear in the XML after ElectionIdentifier closes,
        // so they are not available during registerElection. By the time the first region is
        // processed they are in the map, so we capture them here once.
        if (election.getNumberOfSeats() == null && electionData.get(NUMBER_OF_SEATS) != null) {
            election.setNumberOfSeats(parseLongOrNull(electionData.get(NUMBER_OF_SEATS)));
            election.setPreferenceThreshold(parseLongOrNull(electionData.get(PREFERENCE_THRESHOLD)));
            electionRepository.save(election);
        }

        String category = electionData.get(REGION_REGION_CATEGORY);
        if (!"KIESKRING".equals(category)) return;

        Long contestId = parseLongOrNull(electionData.get(REGION_REGION_NUMBER));
        if (contestId == null) return;

        if (constituencyRepository.findByElectionIdAndContestId(election.getId(), contestId).isPresent()) {
            log.warn("Constituency with contestId {} already exists, skipping", contestId);
            return;
        }

        Constituency constituency = new Constituency();
        constituency.setContestId(contestId);
        constituency.setElection(election);
        constituency.setName(electionData.get(REGION_NAME));
        constituencyRepository.save(constituency);
    }

    @Override
    public void registerParty(Map<String, String> electionData) {
        String name = electionData.get(REGISTERED_APPELLATION);
        Long affiliationId = parseLongOrNull(electionData.get(AFFILIATION_IDENTIFIER_ID));
        Party party = partyRepository.findByElectionIdAndName(election.getId(), name)
                .orElseGet(() -> {
                    Party p = new Party();
                    p.setName(name);
                    p.setElection(election);
                    if (affiliationId != null) p.setAffiliationId(affiliationId);
                    return partyRepository.save(p);
                });
        if (affiliationId != null && !affiliationId.equals(party.getAffiliationId())) {
            party.setAffiliationId(affiliationId);
            partyRepository.save(party);
        }
        election.getParties().add(party);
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
