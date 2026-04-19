package com.sem3_5.elections.service;

import com.sem3_5.elections.model.Candidate;

import java.util.List;

public interface ICandidateService {

    List<Candidate> getAllCandidates();

    Candidate getCandidateById(Long candidateId);

}
