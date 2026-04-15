package com.sem3_5.elections.service;

import com.sem3_5.elections.model.Candidate;

import java.util.Set;

public interface ICandidateService {

    Set<Candidate> getAllCandidates();

    Candidate getCandidateById(Long candidateId);

}
