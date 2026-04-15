package com.sem3_5.elections.service;
 
import java.util.List;
 
import org.springframework.stereotype.Service;

import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Candidate;
import com.sem3_5.elections.repository.CandidateRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class CandidateService implements ICandidateService {
    private final DutchElectionService electionService;
    private final CandidateRepository candidateRepository;

    @Override
    public List<Candidate> getAllCandidates(String electionId) {
        Election election = electionService.getElection(electionId);
        if (election == null) return List.of();
        return election.getCandidates();
    }
}