package com.sem3_5.elections.service;

import com.sem3_5.elections.model.Candidate;

import java.util.List;

/**
 * Service interface defining candidate business operations.
 */
public interface CandidateService {

    List<Candidate> getAllCandidates();

    Candidate getCandidateById(Long candidateId);

}
