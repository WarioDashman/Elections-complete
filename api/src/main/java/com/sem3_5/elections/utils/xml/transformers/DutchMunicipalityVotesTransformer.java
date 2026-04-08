package com.sem3_5.elections.utils.xml.transformers;

import com.sem3_5.elections.model.Constituency;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Municipality;
import com.sem3_5.elections.repository.ConstituencyRepository;
import com.sem3_5.elections.repository.MunicipalityRepository;
import com.sem3_5.elections.utils.xml.TagAndAttributeNames;
import com.sem3_5.elections.utils.xml.VotesTransformer;

import java.util.Map;

/**
 * Transforms municipality-level vote data into the appropriate model classes.
 * Handles aggregated party votes per municipality and municipality metadata
 * (cast, counted, rejected votes) from the Telling_gemeente XML files.
 */
public class DutchMunicipalityVotesTransformer implements VotesTransformer, TagAndAttributeNames {
    private final Election election;
    private final MunicipalityRepository municipalityRepository;
    private final ConstituencyRepository constituencyRepository;
    private String currentMunicipalityName;

    /**
     * Creates a new transformer for handling the votes at the municipality level. It expects an instance of
     * Election that can be used for storing the results.
     * @param election the election in which the votes wil be stored.
     * @param municipalityRepository the repository used to persist municipality data.
     * @param constituencyRepository the repository used to look up constituency data.
     */
    public DutchMunicipalityVotesTransformer(Election election, MunicipalityRepository municipalityRepository, ConstituencyRepository constituencyRepository) {
        this.election = election;
        this.municipalityRepository = municipalityRepository;
        this.constituencyRepository = constituencyRepository;
    }

    @Override
    public void registerPartyVotes(boolean aggregated, Map<String, String> electionData) {
        if (!aggregated || currentMunicipalityName == null) return;

        String party = electionData.get(REGISTERED_NAME);
        String votesStr = electionData.get(VALID_VOTES);
        if (party == null || votesStr == null) return;

        try {
            election.addMunicipalityVotes(currentMunicipalityName, party, Integer.parseInt(votesStr));
        } catch (NumberFormatException e) {
            System.err.println("Invalid municipality votes for " + party + ": " + votesStr);
        }
    }

    @Override
    public void registerCandidateVotes(boolean aggregated, Map<String, String> electionData) {
        // Candidate votes at municipality level are not stored at this time
    }

    @Override
    public void registerMetadata(boolean aggregated, Map<String, String> electionData) {
        if (!aggregated) return;

        String contestId = electionData.get(CONTEST_IDENTIFIER_ID);
        Constituency constituency = constituencyRepository
                .findByElectionIdAndContestId(election.getId(), contestId)
                .orElse(null);

        String municipalityName = electionData.get(AUTHORITY_IDENTIFIER);
        currentMunicipalityName = municipalityName;

        if (municipalityRepository.findByElectionIdAndName(election.getId(), municipalityName).isPresent()) {
            return;
        }

        Municipality municipality = new Municipality();
        municipality.setElectionId(election.getId());
        municipality.setConstituency(constituency);
        municipality.setName(municipalityName);
        municipality.setCast(parseIntOrNull(electionData.get(CAST)));
        municipality.setTotalCounted(parseIntOrNull(electionData.get(TOTAL_COUNTED)));
        municipality.setInvalidVotes(parseIntOrNull(electionData.get(REJECTED_VOTES_INVALID)));
        municipality.setBlankVotes(parseIntOrNull(electionData.get(REJECTED_VOTES_BLANCO)));

        municipalityRepository.save(municipality);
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
