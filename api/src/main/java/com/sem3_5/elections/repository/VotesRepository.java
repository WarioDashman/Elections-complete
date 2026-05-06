package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.Votes;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class VotesRepository extends EntityRepository<Votes> {
    public VotesRepository() {
        super(Votes.class);
    }
}
