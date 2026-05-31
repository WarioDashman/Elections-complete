package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.Votes;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Repository for Votes persistence, providing JPQL query methods.
 */
@Repository
@Transactional
public class VotesRepository extends EntityRepository<Votes> {
    public VotesRepository() {
        super(Votes.class);
    }

    /**
     * Returns all party-level vote records for the given election, grouped by constituency.
     * Candidate-level votes (where candidate is not null) are excluded.
     *
     * @param electionId the election identifier
     * @return list of party votes across all constituencies
     */
    public List<Votes> findAllPartyVotesByElection(String electionId) {
        return entityManager.createQuery(
                "SELECT v FROM Votes v JOIN FETCH v.party JOIN FETCH v.constituency " +
                "WHERE v.constituency.election.id = :electionId " +
                "AND v.candidate IS NULL",
                Votes.class)
                .setParameter("electionId", electionId)
                .getResultList();
    }

    /**
     * Returns party-level votes for a specific constituency within an election.
     *
     * @param electionId       the election identifier
     * @param constituencyName the constituency name
     * @return list of party votes for that constituency
     */
    public List<Votes> findPartyVotesByConstituency(String electionId, String constituencyName) {
        return entityManager.createQuery(
                "SELECT v FROM Votes v JOIN FETCH v.party " +
                "WHERE v.constituency.election.id = :electionId " +
                "AND v.constituency.name = :name " +
                "AND v.candidate IS NULL",
                Votes.class)
                .setParameter("electionId", electionId)
                .setParameter("name", constituencyName)
                .getResultList();
    }

    /**
     * Returns party-level votes for a specific municipality within an election.
     * Polling-station-level sub-entries are excluded.
     *
     * @param electionId      the election identifier
     * @param municipalityName the municipality name
     * @return list of party votes for that municipality
     */
    public List<Votes> findPartyVotesByMunicipality(String electionId, String municipalityName) {
        return entityManager.createQuery(
                "SELECT v FROM Votes v JOIN FETCH v.party " +
                "WHERE v.municipality.election.id = :electionId " +
                "AND v.municipality.name = :name " +
                "AND v.candidate IS NULL " +
                "AND v.pollingStation IS NULL",
                Votes.class)
                .setParameter("electionId", electionId)
                .setParameter("name", municipalityName)
                .getResultList();
    }

    /**
     * Returns party-level votes for a specific polling station within an election.
     *
     * @param electionId       the election identifier
     * @param pollingStationId the polling station's database ID
     * @return list of party votes for that polling station
     */
    public List<Votes> findPartyVotesByPollingStation(String electionId, Long pollingStationId) {
        return entityManager.createQuery(
                "SELECT v FROM Votes v JOIN FETCH v.party " +
                "WHERE v.pollingStation.election.id = :electionId " +
                "AND v.pollingStation.id = :id " +
                "AND v.candidate IS NULL",
                Votes.class)
                .setParameter("electionId", electionId)
                .setParameter("id", pollingStationId)
                .getResultList();
    }

    /**
     * Returns candidate-level votes for a specific constituency within an election.
     *
     * @param electionId       the election identifier
     * @param constituencyName the constituency name
     * @return list of candidate votes for that constituency
     */
    public List<Votes> findCandidateVotesByConstituency(String electionId, String constituencyName) {
        return entityManager.createQuery(
                "SELECT v FROM Votes v JOIN FETCH v.party JOIN FETCH v.candidate " +
                "WHERE v.constituency.election.id = :electionId " +
                "AND v.constituency.name = :name " +
                "AND v.candidate IS NOT NULL",
                Votes.class)
                .setParameter("electionId", electionId)
                .setParameter("name", constituencyName)
                .getResultList();
    }

    /**
     * Returns candidate-level votes for a specific municipality within an election.
     * Polling-station-level sub-entries are excluded.
     *
     * @param electionId       the election identifier
     * @param municipalityName the municipality name
     * @return list of candidate votes for that municipality
     */
    public List<Votes> findCandidateVotesByMunicipality(String electionId, String municipalityName) {
        return entityManager.createQuery(
                "SELECT v FROM Votes v JOIN FETCH v.party JOIN FETCH v.candidate " +
                "WHERE v.municipality.election.id = :electionId " +
                "AND v.municipality.name = :name " +
                "AND v.candidate IS NOT NULL " +
                "AND v.pollingStation IS NULL",
                Votes.class)
                .setParameter("electionId", electionId)
                .setParameter("name", municipalityName)
                .getResultList();
    }

    /**
     * Returns candidate-level votes for a specific polling station within an election.
     *
     * @param electionId       the election identifier
     * @param pollingStationId the polling station's database ID
     * @return list of candidate votes for that polling station
     */
    public List<Votes> findCandidateVotesByPollingStation(String electionId, Long pollingStationId) {
        return entityManager.createQuery(
                "SELECT v FROM Votes v JOIN FETCH v.party JOIN FETCH v.candidate " +
                "WHERE v.pollingStation.election.id = :electionId " +
                "AND v.pollingStation.id = :id " +
                "AND v.candidate IS NOT NULL",
                Votes.class)
                .setParameter("electionId", electionId)
                .setParameter("id", pollingStationId)
                .getResultList();
    }
}
