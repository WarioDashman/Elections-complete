package com.sem3_5.elections.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.sem3_5.elections.model.Reply;

/**
 * Repository for Reply persistence, providing JPQL query methods.
 */
/**
 * Repository for Reply persistence, providing JPQL query methods.
 */
@Repository
@Transactional
public class ReplyRepository extends EntityRepository<Reply> {
    public ReplyRepository() {
        super(Reply.class);
    }

    @Override
    public Reply findById(String id) {
        return entityManager.find(Reply.class, Long.valueOf(id));
    }

    public List<Reply> findByForumId(String forumId) {
        return entityManager
                .createQuery("SELECT r FROM Reply r WHERE r.forum.id = :forumId", Reply.class)
                .setParameter("forumId", Long.valueOf(forumId))
                .getResultList();
    }

    public List<Reply> findByAuthorId(String authorId) {
        return entityManager
                .createQuery("SELECT r FROM Reply r WHERE r.author.id = :authorId AND r.deleted = false", Reply.class)
                .setParameter("authorId", UUID.fromString(authorId))
                .getResultList();
    }
}
