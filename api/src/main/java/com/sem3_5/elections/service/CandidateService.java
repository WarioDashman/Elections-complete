package com.sem3_5.elections.service;

import com.sem3_5.elections.model.Candidate;

import java.util.List;

/**
 * Service interface defining candidate business operations.
 */
public interface CandidateService {

    /**
     * Returns all candidates in the database.
     *
     * @return list of all candidates
     */
    List<Candidate> getAllCandidates();

    /**
     * Returns the candidate with the given database ID, or {@code null} if not found.
     *
     * @param candidateId the candidate's database ID
     * @return matching candidate, or {@code null}
     */
    Candidate getCandidateById(Long candidateId);

}
