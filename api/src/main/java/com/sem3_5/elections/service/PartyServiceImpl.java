package com.sem3_5.elections.service;
 
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.repository.PartyRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

/**
 * A service that is responsible for handling Party related business logic for a given election.
 */
/**
 * Implementation of {@link PartyService} providing Party business logic.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PartyServiceImpl implements PartyService {
    private final PartyRepository partyRepository;

    @Override
    public List<Party> getAllParties(String electionId) {
        return partyRepository.findByElectionId(electionId);
    }
    @Override
    public Optional<Party> getPartyById(String electionId, String partyId) {
        return partyRepository.findByElectionIdAndName(electionId, partyId);
    }
}