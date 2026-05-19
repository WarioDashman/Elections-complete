package com.sem3_5.elections.repository;

import org.springframework.stereotype.Repository;

import com.sem3_5.elections.model.Party;

import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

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

    public List<Party> findByElectionId(String electionId) {
        return entityManager.createQuery(
                "SELECT p FROM Party p WHERE p.electionId = :electionId",
                Party.class)
                .setParameter("electionId", electionId)
                .getResultList();
    }

    public Party findByLongId(Long id) {
        return entityManager.find(Party.class, id);
    }
}
