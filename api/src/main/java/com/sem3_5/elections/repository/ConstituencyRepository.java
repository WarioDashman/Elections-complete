package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.Candidate;
import com.sem3_5.elections.model.Constituency;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Constituency persistence, providing JPQL query methods.
 */
/**
 * Repository for Constituency persistence, providing JPQL query methods.
 */
@Repository
@Transactional
public class ConstituencyRepository extends EntityRepository<Constituency> {

    public ConstituencyRepository() {
        super(Constituency.class);
    }

    public Optional<Constituency> findById(Long id) {
        return Optional.ofNullable(entityManager.find(Constituency.class, id));
    }

    public Optional<Constituency> findByElectionIdAndContestId(String electionId, Long contestId) {
        return entityManager.createQuery(
                "SELECT c FROM Constituency c WHERE c.electionId = :electionId AND c.contestId = :contestId",
                Constituency.class
        ).setParameter("electionId", electionId)
                .setParameter("contestId", contestId)
                .getResultStream()
                .findFirst();
    }

    public List<Constituency> findByElectionId(String electionId) {
        return entityManager.createQuery(
                        "SELECT c FROM Constituency c WHERE c.electionId = :electionId",
                        Constituency.class
                )
                .setParameter("electionId", electionId)
                .getResultList();
    }

}
