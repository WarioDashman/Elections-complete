package com.sem3_5.elections.service;
 
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.repository.PartyRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

/**
 * A service that is responsible for handling Party related business logic for a given election.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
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
    public Optional<Party> getPartyById(String electionId, String partyId) {
        return partyRepository.findByElectionIdAndName(electionId, partyId);
    }
}