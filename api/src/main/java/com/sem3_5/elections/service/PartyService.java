package com.sem3_5.elections.service;
 
import java.util.List;
 
import org.springframework.stereotype.Service;

import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.repository.PartyRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class PartyService implements IPartyService {
    private final DutchElectionService electionService;
    private final PartyRepository partyRepository;

    @Override
    public List<Party> getAllParties(String electionId) {
        Election election = electionService.getElection(electionId);
        if (election == null) return List.of();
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