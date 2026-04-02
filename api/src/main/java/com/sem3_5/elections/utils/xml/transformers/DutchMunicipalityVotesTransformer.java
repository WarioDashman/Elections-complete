package com.sem3_5.elections.utils.xml.transformers;

import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Municipality;
import com.sem3_5.elections.repository.MunicipalityRepository;
import com.sem3_5.elections.utils.xml.TagAndAttributeNames;
import com.sem3_5.elections.utils.xml.VotesTransformer;

import java.util.Map;

/**
 * Just prints to content of electionData to the standard output.>br/>
 * <b>This class needs heavy modification!</b>
 */
public class DutchMunicipalityVotesTransformer implements VotesTransformer, TagAndAttributeNames {
    private final Election election;
    private final MunicipalityRepository municipalityRepository;

    /**
     * Creates a new transformer for handling the votes at the municipality level. It expects an instance of
     * Election that can be used for storing the results.
     * @param election the election in which the votes wil be stored.
     */
    public DutchMunicipalityVotesTransformer(Election election, MunicipalityRepository municipalityRepository) {
        this.election = election;
        this.municipalityRepository = municipalityRepository;
    }

    @Override
    public void registerPartyVotes(boolean aggregated, Map<String, String> electionData) {
        System.out.printf("%s party votes: %s\n", aggregated ? "Municipality" : "Polling station", electionData);
    }

    @Override
    public void registerCandidateVotes(boolean aggregated, Map<String, String> electionData) {
        System.out.printf("%s candidate votes: %s\n", aggregated ? "Municipality" : "Polling station", electionData);
    }

    @Override
    public void registerMetadata(boolean aggregated, Map<String, String> electionData) {
        if (!aggregated) return; // polling station level, skip

        Municipality municipality = new Municipality();
        municipality.setElectionId(election.getId());
        municipality.setName(electionData.get(AUTHORITY_IDENTIFIER));
        municipality.setCast(parseIntOrNull(electionData.get(CAST)));
        municipality.setTotalCounted(parseIntOrNull(electionData.get(TOTAL_COUNTED)));
        municipality.setInvalidVotes(parseIntOrNull(electionData.get(REJECTED_VOTES_INVALID)));
        municipality.setBlankVotes(parseIntOrNull(electionData.get(REJECTED_VOTES_BLANCO)));
        System.out.println(municipality);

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
