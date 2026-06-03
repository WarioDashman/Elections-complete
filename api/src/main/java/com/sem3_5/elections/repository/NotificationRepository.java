package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.Notification;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Repository for Notification persistence, providing JPQL query methods.
 */
@Repository
@Transactional
public class NotificationRepository extends EntityRepository<Notification> {

    public NotificationRepository() {
        super(Notification.class);
    }

    /**
     * Returns the 50 most recent notifications for the given account, newest first.
     *
     * @param accountId the account's UUID
     * @return list of notifications, ordered by creation date descending
     */
    public List<Notification> findByAccountId(UUID accountId) {
        return entityManager.createQuery(
                "SELECT n FROM Notification n WHERE n.account.id = :accountId ORDER BY n.createdAt DESC",
                Notification.class)
                .setParameter("accountId", accountId)
                .setMaxResults(50)
                .getResultList();
    }

    /**
     * Returns the number of unread notifications for the given account.
     *
     * @param accountId the account's UUID
     * @return count of unread notifications
     */
    public long countUnreadByAccountId(UUID accountId) {
        return entityManager.createQuery(
                "SELECT COUNT(n) FROM Notification n WHERE n.account.id = :accountId AND n.isRead = false",
                Long.class)
                .setParameter("accountId", accountId)
                .getSingleResult();
    }

    /**
     * Marks all unread notifications for the given account as read.
     *
     * @param accountId the account's UUID
     */
    public void markAllReadByAccountId(UUID accountId) {
        entityManager.createQuery(
                "UPDATE Notification n SET n.isRead = true WHERE n.account.id = :accountId AND n.isRead = false")
                .setParameter("accountId", accountId)
                .executeUpdate();
    }
}
