package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.Notification;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Repository for Notification persistence, providing JPQL query methods.
 */
/**
 * Repository for Notification persistence, providing JPQL query methods.
 */
@Repository
@Transactional
public class NotificationRepository extends EntityRepository<Notification> {

    public NotificationRepository() {
        super(Notification.class);
    }

    public List<Notification> findByAccountId(UUID accountId) {
        return entityManager.createQuery(
                "SELECT n FROM Notification n WHERE n.account.id = :accountId ORDER BY n.createdAt DESC",
                Notification.class)
                .setParameter("accountId", accountId)
                .setMaxResults(50)
                .getResultList();
    }

    public long countUnreadByAccountId(UUID accountId) {
        return entityManager.createQuery(
                "SELECT COUNT(n) FROM Notification n WHERE n.account.id = :accountId AND n.read = false",
                Long.class)
                .setParameter("accountId", accountId)
                .getSingleResult();
    }

    public void markAllReadByAccountId(UUID accountId) {
        entityManager.createQuery(
                "UPDATE Notification n SET n.read = true WHERE n.account.id = :accountId AND n.read = false")
                .setParameter("accountId", accountId)
                .executeUpdate();
    }
}
