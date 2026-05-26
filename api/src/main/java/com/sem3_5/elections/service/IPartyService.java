package com.sem3_5.elections.service;

import java.util.List;
import java.util.Optional;

import com.sem3_5.elections.model.Party;

public interface IPartyService {

    List<Party> getAllParties(String electionId);

    Optional<Party> getPartyById(String electionId, String partyId);
    
}
