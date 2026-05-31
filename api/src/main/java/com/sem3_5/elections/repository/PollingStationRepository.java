package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.PollingStation;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Repository for PollingStation persistence, providing JPQL query methods.
 */
/**
 * Repository for PollingStation persistence, providing JPQL query methods.
 */
@Repository
@Transactional
public class PollingStationRepository extends EntityRepository<PollingStation> {
    public PollingStationRepository() {
        super(PollingStation.class);
    }

    @Override
    public PollingStation findById(String id) {
        return entityManager.find(PollingStation.class, Long.valueOf(id));
    }

    public PollingStation findByStationId(String stationId) {
        return entityManager.createQuery(
                "SELECT p FROM PollingStation p WHERE p.stationId = :stationId",
                PollingStation.class)
                .setParameter("stationId", stationId)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public Optional<PollingStation> findByElectionIdAndStationId(String electionId, String stationId) {
        return entityManager.createQuery(
                "SELECT p FROM PollingStation p WHERE p.election.id = :electionId AND p.stationId = :stationId",
                PollingStation.class)
                .setParameter("electionId", electionId)
                .setParameter("stationId", stationId)
                .getResultStream()
                .findFirst();
    }
}
