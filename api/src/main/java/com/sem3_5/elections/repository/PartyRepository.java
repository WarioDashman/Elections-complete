package com.sem3_5.elections.repository;

import org.springframework.stereotype.Repository;

import com.sem3_5.elections.model.Party;

import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class PartyRepository extends EntityRepository<Party> {
    public PartyRepository() {
        super(Party.class);
    }
}
