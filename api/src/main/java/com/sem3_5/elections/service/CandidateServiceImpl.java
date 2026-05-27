package com.sem3_5.elections.service;

import com.sem3_5.elections.model.Candidate;
import com.sem3_5.elections.repository.CandidateRepository;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;

import java.util.List;

import lombok.RequiredArgsConstructor;

/**
 * Implementation of {@link CandidateService} providing candidate business logic.
 */
/**
 * Implementation of {@link CandidateService} providing Candidate business logic.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class CandidateServiceImpl implements CandidateService {
    private final CandidateRepository candidateRepository;

    @Override
    public List<Candidate> getAllCandidates() {
        return candidateRepository.findAll();
    }

    @Override
    public Candidate getCandidateById(Long candidateId) {
        return candidateRepository.findById(candidateId)
                .orElse(null);
    }
}
