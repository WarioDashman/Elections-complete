package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.Candidate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Candidate persistence, providing JPQL query methods.
 */
/**
 * Repository for Candidate persistence, providing JPQL query methods.
 */
@Repository
@Transactional
public class CandidateRepository extends EntityRepository<Candidate> {
    public CandidateRepository() {
        super(Candidate.class);
    }

    public Optional<Candidate> findById(Long id) {
        return Optional.ofNullable(entityManager.find(Candidate.class, id));
    }

    public List<Candidate> findByElectionIdAndPartyName(String electionId, String partyName) {
        return entityManager.createQuery(
                "SELECT c FROM Candidate c JOIN FETCH c.party WHERE c.election.id = :electionId AND c.party.name = :partyName",
                Candidate.class)
                .setParameter("electionId", electionId)
                .setParameter("partyName", partyName)
                .getResultList();
    }

    public List<Candidate> findByPartyId(Long partyId) {
        return entityManager.createQuery(
                "SELECT c FROM Candidate c WHERE c.party.id = :partyId",
                Candidate.class)
                .setParameter("partyId", partyId)
                .getResultList();
    }

    public boolean existsByElectionId(String electionId) {
        return entityManager.createQuery(
                "SELECT COUNT(c) FROM Candidate c WHERE c.election.id = :electionId",
                Long.class)
                .setParameter("electionId", electionId)
                .getSingleResult() > 0;
    }
}
