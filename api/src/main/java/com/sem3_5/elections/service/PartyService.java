package com.sem3_5.elections.service;

import java.util.List;
import java.util.Optional;

import com.sem3_5.elections.model.Party;

/**
 * Service interface defining party business operations.
 */
public interface PartyService {

    /**
     * Returns all parties that participated in the given election.
     *
     * @param electionId the election identifier
     * @return list of parties for that election
     */
    List<Party> getAllParties(String electionId);

    /**
     * Returns the party matching the given election and party name, or an empty Optional if not found.
     *
     * @param electionId the election identifier
     * @param partyId    the party name used as identifier (e.g. "D66")
     * @return Optional containing the party, or empty
     */
    Optional<Party> getPartyById(String electionId, String partyId);

}
