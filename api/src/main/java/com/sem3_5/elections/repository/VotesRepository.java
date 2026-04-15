package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.Votes;
import org.springframework.stereotype.Repository;
import jakarta.transaction.Transactional;

@Repository
@Transactional
public class VotesRepository extends EntityRepository<Votes> {
    public VotesRepository() {
        super(Votes.class);
    }
}
