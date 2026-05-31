package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.Votes;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Repository for Votes persistence, providing JPQL query methods.
 */
/**
 * Repository for Votes persistence, providing JPQL query methods.
 */
@Repository
@Transactional
public class VotesRepository extends EntityRepository<Votes> {
    public VotesRepository() {
        super(Votes.class);
    }

    public List<Votes> findAllPartyVotesByElection(String electionId) {
        return entityManager.createQuery(
                "SELECT v FROM Votes v JOIN FETCH v.party JOIN FETCH v.constituency " +
                "WHERE v.constituency.election.id = :electionId " +
                "AND v.candidate IS NULL",
                Votes.class)
                .setParameter("electionId", electionId)
                .getResultList();
    }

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
