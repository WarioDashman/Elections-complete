package com.sem3_5.elections.repository;

import org.springframework.stereotype.Repository;

import com.sem3_5.elections.model.Candidate;

import jakarta.transaction.Transactional;

@Repository
@Transactional
public class CandidateRepository extends EntityRepository<Candidate> {
    public CandidateRepository() {
        super(Candidate.class);
    }
}
