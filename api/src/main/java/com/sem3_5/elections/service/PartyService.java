package com.sem3_5.elections.service;

import java.util.List;
import java.util.Optional;

import com.sem3_5.elections.model.Party;

/**
 * Service interface defining party business operations.
 */
public interface PartyService {

    List<Party> getAllParties(String electionId);

    Optional<Party> getPartyById(String electionId, String partyId);
    
}
