package com.sem3_5.elections.service;

import java.util.List;

import com.sem3_5.elections.model.Party;

public interface IPartyService {

    List<Party> getAllParties();

    Party getPartyById(String partyId);
    
}
