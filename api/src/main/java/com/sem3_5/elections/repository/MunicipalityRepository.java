package com.sem3_5.elections.repository;

import org.springframework.stereotype.Repository;

import com.sem3_5.elections.model.Municipality;

import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

/**
 * Repository for Municipality persistence, providing JPQL query methods.
 */
@Repository
@Transactional
public class MunicipalityRepository extends EntityRepository<Municipality> {
    public MunicipalityRepository() {
        super(Municipality.class);
    }

    /**
     * Returns the municipality matching the given election and name combination.
     *
     * @param electionId the election identifier
     * @param name       the municipality name
     * @return Optional containing the municipality, or empty
     */
    public Optional<Municipality> findByElectionIdAndName(String electionId, String name) {
        return entityManager.createQuery(
                "SELECT m FROM Municipality m WHERE m.election.id = :electionId AND m.name = :name",
                Municipality.class)
                .setParameter("electionId", electionId)
                .setParameter("name", name)
                .getResultStream()
                .findFirst();
    }
}
