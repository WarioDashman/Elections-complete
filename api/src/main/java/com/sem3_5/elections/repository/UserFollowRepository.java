package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.UserFollow;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Repository for UserFollow persistence, providing JPQL query methods.
 */
/**
 * Repository for UserFollow persistence, providing JPQL query methods.
 */
@Repository
@Transactional
public class UserFollowRepository extends EntityRepository<UserFollow> {

    public UserFollowRepository() {
        super(UserFollow.class);
    }

    public boolean existsByFollowerIdAndFollowingId(UUID followerId, UUID followingId) {
        Long count = entityManager.createQuery(
                "SELECT COUNT(f) FROM UserFollow f WHERE f.follower.id = :followerId AND f.following.id = :followingId",
                Long.class)
                .setParameter("followerId", followerId)
                .setParameter("followingId", followingId)
                .getSingleResult();
        return count > 0;
    }

    public void deleteByFollowerIdAndFollowingId(UUID followerId, UUID followingId) {
        entityManager.createQuery(
                "DELETE FROM UserFollow f WHERE f.follower.id = :followerId AND f.following.id = :followingId")
                .setParameter("followerId", followerId)
                .setParameter("followingId", followingId)
                .executeUpdate();
    }

    /** Returns the IDs of all accounts that follow the given user. */
    public List<UUID> findFollowerIds(UUID followingId) {
        return entityManager.createQuery(
                "SELECT f.follower.id FROM UserFollow f WHERE f.following.id = :followingId",
                UUID.class)
                .setParameter("followingId", followingId)
                .getResultList();
    }

    /** Returns the IDs of all accounts that the given user follows. */
    public List<UUID> findFollowingIds(UUID followerId) {
        return entityManager.createQuery(
                "SELECT f.following.id FROM UserFollow f WHERE f.follower.id = :followerId",
                UUID.class)
                .setParameter("followerId", followerId)
                .getResultList();
    }

    public long countFollowers(UUID followingId) {
        return entityManager.createQuery(
                "SELECT COUNT(f) FROM UserFollow f WHERE f.following.id = :followingId",
                Long.class)
                .setParameter("followingId", followingId)
                .getSingleResult();
    }

    public long countFollowing(UUID followerId) {
        return entityManager.createQuery(
                "SELECT COUNT(f) FROM UserFollow f WHERE f.follower.id = :followerId",
                Long.class)
                .setParameter("followerId", followerId)
                .getSingleResult();
    }
}
