package com.sem3_5.elections.service;
 
import java.util.List;
 
import org.springframework.stereotype.Service;

import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.repository.PartyRepository;
import com.sem3_5.elections.repository.EntityRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
 
@Service
@RequiredArgsConstructor
@Transactional
public class PartyService implements IPartyService {
    private final PartyRepository partyRepository;
    private final EntityRepository<Election> entityRepository;
 
    @Override
    public List<Party> getAllParties() {
        List<Party> parties = partyRepository.findAll();
        Election election = entityRepository.findById(parties.get(0).getElectionId());
        return election.getParties();
    }
 
    @Override
    public Party getPartyById(String partyId) {
        Party party = partyRepository.findById(partyId);
        if (party == null) {
            return null;
        }
        return party;
    }
}