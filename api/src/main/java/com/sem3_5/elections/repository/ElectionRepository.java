package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.Election;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Repository;

@Repository
@Transactional
public class ElectionRepository extends EntityRepository<Election> {
    public ElectionRepository() {
        super(Election.class);
    }
}
