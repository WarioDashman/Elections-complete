package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.Candidate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Repository;

@Repository
@Transactional
public class CandidateRepository extends EntityRepository<Candidate> {
    public CandidateRepository() {
        super(Candidate.class);
    }
}
