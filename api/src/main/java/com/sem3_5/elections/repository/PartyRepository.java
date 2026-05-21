package com.sem3_5.elections.repository;

import org.springframework.stereotype.Repository;

import com.sem3_5.elections.model.Party;

import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * A repository that is responsible for handling Party related database operations. It extends the EntityRepository class, which provides basic CRUD 
 * operations for the Party entity.
 */

@Repository
@Transactional
public class PartyRepository extends EntityRepository<Party> {
    public PartyRepository() {
        super(Party.class);
    }

    public Optional<Party> findByElectionIdAndName(String electionId, String name) {
        return entityManager.createQuery(
                "SELECT p FROM Party p WHERE p.electionId = :electionId AND p.name = :name",
                Party.class)
                .setParameter("electionId", electionId)
                .setParameter("name", name)
                .getResultStream()
                .findFirst();
    }
}
