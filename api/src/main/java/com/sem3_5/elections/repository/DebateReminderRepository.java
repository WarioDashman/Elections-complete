package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.DebateReminder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Repository for DebateReminder persistence.
 */
@Repository
@Transactional
public class DebateReminderRepository extends EntityRepository<DebateReminder> {

    public DebateReminderRepository() {
        super(DebateReminder.class);
    }

    public List<DebateReminder> findByAccountId(UUID accountId) {
        return entityManager.createQuery(
                "SELECT r FROM DebateReminder r WHERE r.account.id = :accountId ORDER BY r.debateDate ASC",
                DebateReminder.class)
                .setParameter("accountId", accountId)
                .getResultList();
    }

    public boolean existsByAccountIdAndDebateId(UUID accountId, String debateId) {
        Long count = entityManager.createQuery(
                "SELECT COUNT(r) FROM DebateReminder r WHERE r.account.id = :accountId AND r.debateId = :debateId",
                Long.class)
                .setParameter("accountId", accountId)
                .setParameter("debateId", debateId)
                .getSingleResult();
        return count > 0;
    }

    public void deleteByAccountIdAndDebateId(UUID accountId, String debateId) {
        entityManager.createQuery(
                "DELETE FROM DebateReminder r WHERE r.account.id = :accountId AND r.debateId = :debateId")
                .setParameter("accountId", accountId)
                .setParameter("debateId", debateId)
                .executeUpdate();
    }

    /** Returns all reminders whose debate is on the given date — used by the daily scheduler. */
    public List<DebateReminder> findByDebateDate(LocalDate date) {
        return entityManager.createQuery(
                "SELECT r FROM DebateReminder r WHERE r.debateDate = :date",
                DebateReminder.class)
                .setParameter("date", date)
                .getResultList();
    }
}
