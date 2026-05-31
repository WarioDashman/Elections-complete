package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.Candidate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Candidate persistence, providing JPQL query methods.
 */
@Repository
@Transactional
public class CandidateRepository extends EntityRepository<Candidate> {
    public CandidateRepository() {
        super(Candidate.class);
    }

    /**
     * Returns the candidate with the given database ID, or an empty Optional if not found.
     *
     * @param id the candidate's database ID
     * @return Optional containing the candidate, or empty
     */
    public Optional<Candidate> findById(Long id) {
        return Optional.ofNullable(entityManager.find(Candidate.class, id));
    }

    /**
     * Returns all candidates for a given election and party name.
     *
     * @param electionId the election identifier (e.g. "TK2023")
     * @param partyName  the party name (e.g. "D66")
     * @return list of matching candidates
     */
    public List<Candidate> findByElectionIdAndPartyName(String electionId, String partyName) {
        return entityManager.createQuery(
                "SELECT c FROM Candidate c JOIN FETCH c.party WHERE c.election.id = :electionId AND c.party.name = :partyName",
                Candidate.class)
                .setParameter("electionId", electionId)
                .setParameter("partyName", partyName)
                .getResultList();
    }

    /**
     * Returns all candidates belonging to the given party.
     *
     * @param partyId the party's database ID
     * @return list of candidates for that party
     */
    public List<Candidate> findByPartyId(Long partyId) {
        return entityManager.createQuery(
                "SELECT c FROM Candidate c WHERE c.party.id = :partyId",
                Candidate.class)
                .setParameter("partyId", partyId)
                .getResultList();
    }

    /**
     * Returns {@code true} if at least one candidate exists for the given election.
     *
     * @param electionId the election identifier
     * @return {@code true} if candidates exist, {@code false} otherwise
     */
    public boolean existsByElectionId(String electionId) {
        return entityManager.createQuery(
                "SELECT COUNT(c) FROM Candidate c WHERE c.election.id = :electionId",
                Long.class)
                .setParameter("electionId", electionId)
                .getSingleResult() > 0;
    }
}
