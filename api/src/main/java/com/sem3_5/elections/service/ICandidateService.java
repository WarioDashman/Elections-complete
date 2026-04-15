package com.sem3_5.elections.service;

import java.util.List;

import com.sem3_5.elections.model.Candidate;

public interface ICandidateService {

    List<Candidate> getAllCandidates(String electionId);
}
