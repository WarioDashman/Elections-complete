package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.Constituency;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Constituency persistence, providing JPQL query methods.
 */
@Repository
@Transactional
public class ConstituencyRepository extends EntityRepository<Constituency> {

    public ConstituencyRepository() {
        super(Constituency.class);
    }

    /**
     * Returns the constituency with the given database ID, or an empty Optional if not found.
     *
     * @param id the constituency's database ID
     * @return Optional containing the constituency, or empty
     */
    public Optional<Constituency> findById(Long id) {
        return Optional.ofNullable(entityManager.find(Constituency.class, id));
    }

    /**
     * Returns the constituency matching the given election and contest ID combination.
     *
     * @param electionId the election identifier
     * @param contestId  the contest ID from the EML XML
     * @return Optional containing the constituency, or empty
     */
    public Optional<Constituency> findByElectionIdAndContestId(String electionId, Long contestId) {
        return entityManager.createQuery(
                "SELECT c FROM Constituency c WHERE c.election.id = :electionId AND c.contestId = :contestId",
                Constituency.class
        ).setParameter("electionId", electionId)
                .setParameter("contestId", contestId)
                .getResultStream()
                .findFirst();
    }

    /**
     * Returns all constituencies for the given election.
     *
     * @param electionId the election identifier
     * @return list of constituencies in that election
     */
    public List<Constituency> findByElectionId(String electionId, Pageable pageable) {
        return entityManager.createQuery(
                        "SELECT c FROM Constituency c WHERE c.election.id = :electionId",
                        Constituency.class
                )
                .setParameter("electionId", electionId)
                .setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize())
                .getResultList();
    }

}
