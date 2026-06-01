package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.Party;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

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

    /**
     * Returns all parties for the given election.
     *
     * @param electionId the election identifier
     * @return list of parties in that election
     */
    public List<Party> findByElectionId(String electionId) {
        return entityManager.createQuery(
                        "SELECT p FROM Party p WHERE p.election.id = :electionId",
                        Party.class)
                .setParameter("electionId", electionId)
                .getResultList();
    }

    /**
     * Returns the party matching the given election and party name, or an empty Optional if not found.
     *
     * @param electionId the election identifier
     * @param name       the party name (e.g. "D66")
     * @return Optional containing the party, or empty
     */
    public Optional<Party> findByElectionIdAndName(String electionId, String name) {
        return entityManager.createQuery(
                        "SELECT p FROM Party p WHERE p.election.id = :electionId AND p.name = :name",
                        Party.class)
                .setParameter("electionId", electionId)
                .setParameter("name", name)
                .getResultStream()
                .findFirst();
    }

    /**
     * Returns the party with the given numeric database ID, or {@code null} if not found.
     *
     * @param id the party's database ID
     * @return matching party, or {@code null}
     */
    public Party findByLongId(Long id) {
        return entityManager.find(Party.class, id);
    }

}