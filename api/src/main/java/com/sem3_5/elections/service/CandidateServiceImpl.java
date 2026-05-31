package com.sem3_5.elections.service;

import com.sem3_5.elections.model.Candidate;
import com.sem3_5.elections.repository.CandidateRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;

import java.util.List;

import lombok.RequiredArgsConstructor;

/**
 * Implementation of {@link CandidateService} providing candidate business logic.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class CandidateServiceImpl implements CandidateService {
    private static final Logger log = LoggerFactory.getLogger(CandidateServiceImpl.class);

    private final CandidateRepository candidateRepository;

    @Override
    public List<Candidate> getAllCandidates() {
        log.debug("Fetching all candidates");
        List<Candidate> result = candidateRepository.findAll();
        log.info("Fetched {} candidates", result.size());
        return result;
    }

    @Override
    public Candidate getCandidateById(Long candidateId) {
        log.debug("Fetching candidate with id={}", candidateId);
        Candidate candidate = candidateRepository.findById(candidateId).orElse(null);
        if (candidate == null) {
            log.warn("Candidate not found for id={}", candidateId);
        } else {
            log.debug("Found candidate: {} {}", candidate.getFirstName(), candidate.getLastName());
        }
        return candidate;
    }
}
