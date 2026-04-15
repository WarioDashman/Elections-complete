package com.sem3_5.elections.service;

import com.sem3_5.elections.model.Candidate;
import com.sem3_5.elections.repository.CandidateRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CandidateService {
    private final CandidateRepository candidateRepository;

    public Set<Candidate> getCandidates() {
        Set<Candidate> candidates = candidateRepository.findAll();
        return candidates;
    }

    public Candidate getCandidateById(String candidateId) {
        Candidate candidate = candidateRepository.findById(candidateId);
        return candidate;
    }
}
