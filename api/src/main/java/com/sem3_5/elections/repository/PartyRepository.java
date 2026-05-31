package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.Party;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * A repository that is responsible for handling Party related database operations.
 * It provides CRUD operations and custom queries for Party entities.
 */
/**
 * Repository for Party persistence, providing JPQL query methods.
 */
@Repository
@Transactional
public class PartyRepository extends EntityRepository<Party> {

    @PersistenceContext
    private EntityManager entityManager;

    public PartyRepository() {
        super(Party.class);
    }

    public List<Party> findByElectionId(String electionId) {
        return entityManager.createQuery(
                        "SELECT p FROM Party p WHERE p.election.id = :electionId",
                        Party.class)
                .setParameter("electionId", electionId)
                .getResultList();
    }

    public Optional<Party> findByElectionIdAndName(String electionId, String name) {
        return entityManager.createQuery(
                        "SELECT p FROM Party p WHERE p.election.id = :electionId AND p.name = :name",
                        Party.class)
                .setParameter("electionId", electionId)
                .setParameter("name", name)
                .getResultStream()
                .findFirst();
    }

        public Party findByLongId(Long id) {
        return entityManager.find(Party.class, id);
    }

}