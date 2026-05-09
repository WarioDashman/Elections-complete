package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.Votes;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional
public class VotesRepository extends EntityRepository<Votes> {
    public VotesRepository() {
        super(Votes.class);
    }

    // ── Party votes ────────────────────────────────────────────────────────────

    /** All constituency-level party votes for an election. */
    public List<Votes> findAllPartyVotesByElection(String electionId) {
        return entityManager.createQuery(
                "SELECT v FROM Votes v JOIN FETCH v.party JOIN FETCH v.constituency " +
                "WHERE v.constituency.electionId = :electionId " +
                "AND v.candidate IS NULL",
                Votes.class)
                .setParameter("electionId", electionId)
                .getResultList();
    }

    /** Party votes for a specific constituency. */
    public List<Votes> findPartyVotesByConstituency(String electionId, String constituencyName) {
        return entityManager.createQuery(
                "SELECT v FROM Votes v JOIN FETCH v.party " +
                "WHERE v.constituency.electionId = :electionId " +
                "AND v.constituency.name = :name " +
                "AND v.candidate IS NULL",
                Votes.class)
                .setParameter("electionId", electionId)
                .setParameter("name", constituencyName)
                .getResultList();
    }

    /** Party votes for a specific municipality (not per polling station). */
    public List<Votes> findPartyVotesByMunicipality(String electionId, String municipalityName) {
        return entityManager.createQuery(
                "SELECT v FROM Votes v JOIN FETCH v.party " +
                "WHERE v.municipality.electionId = :electionId " +
                "AND v.municipality.name = :name " +
                "AND v.candidate IS NULL " +
                "AND v.pollingStation IS NULL",
                Votes.class)
                .setParameter("electionId", electionId)
                .setParameter("name", municipalityName)
                .getResultList();
    }

    /** Party votes for a specific polling station. */
    public List<Votes> findPartyVotesByPollingStation(String electionId, Long pollingStationId) {
        return entityManager.createQuery(
                "SELECT v FROM Votes v JOIN FETCH v.party " +
                "WHERE v.pollingStation.electionId = :electionId " +
                "AND v.pollingStation.id = :id " +
                "AND v.candidate IS NULL",
                Votes.class)
                .setParameter("electionId", electionId)
                .setParameter("id", pollingStationId)
                .getResultList();
    }

    // ── Candidate votes ────────────────────────────────────────────────────────

    /** Candidate votes for a specific constituency. */
    public List<Votes> findCandidateVotesByConstituency(String electionId, String constituencyName) {
        return entityManager.createQuery(
                "SELECT v FROM Votes v JOIN FETCH v.party JOIN FETCH v.candidate " +
                "WHERE v.constituency.electionId = :electionId " +
                "AND v.constituency.name = :name " +
                "AND v.candidate IS NOT NULL",
                Votes.class)
                .setParameter("electionId", electionId)
                .setParameter("name", constituencyName)
                .getResultList();
    }

    /** Candidate votes for a specific municipality (not per polling station). */
    public List<Votes> findCandidateVotesByMunicipality(String electionId, String municipalityName) {
        return entityManager.createQuery(
                "SELECT v FROM Votes v JOIN FETCH v.party JOIN FETCH v.candidate " +
                "WHERE v.municipality.electionId = :electionId " +
                "AND v.municipality.name = :name " +
                "AND v.candidate IS NOT NULL " +
                "AND v.pollingStation IS NULL",
                Votes.class)
                .setParameter("electionId", electionId)
                .setParameter("name", municipalityName)
                .getResultList();
    }

    /** Candidate votes for a specific polling station. */
    public List<Votes> findCandidateVotesByPollingStation(String electionId, Long pollingStationId) {
        return entityManager.createQuery(
                "SELECT v FROM Votes v JOIN FETCH v.party JOIN FETCH v.candidate " +
                "WHERE v.pollingStation.electionId = :electionId " +
                "AND v.pollingStation.id = :id " +
                "AND v.candidate IS NOT NULL",
                Votes.class)
                .setParameter("electionId", electionId)
                .setParameter("id", pollingStationId)
                .getResultList();
    }
}
