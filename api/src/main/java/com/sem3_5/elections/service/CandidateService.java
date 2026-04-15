package com.sem3_5.elections.service;

import com.sem3_5.elections.model.Candidate;
import com.sem3_5.elections.repository.CandidateRepository;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;

import java.util.LinkedHashSet;
import java.util.Set;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class CandidateService implements ICandidateService {
    private final CandidateRepository candidateRepository;

    @Override
    public Set<Candidate> getAllCandidates() {
        return new LinkedHashSet<>(candidateRepository.findAll());
    }

    @Override
    public Candidate getCandidateById(Long candidateId) {
        return candidateRepository.findById(String.valueOf(candidateId));
    }
}
