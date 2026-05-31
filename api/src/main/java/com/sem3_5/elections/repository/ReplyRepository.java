package com.sem3_5.elections.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.sem3_5.elections.model.Reply;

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

    /**
     * Returns all replies for the given forum.
     *
     * @param forumId the forum's string ID
     * @return list of replies for that forum
     */
    public List<Reply> findByForumId(String forumId) {
        return entityManager
                .createQuery("SELECT r FROM Reply r WHERE r.forum.id = :forumId", Reply.class)
                .setParameter("forumId", Long.valueOf(forumId))
                .getResultList();
    }

    /**
     * Returns all non-deleted replies written by the given author.
     *
     * @param authorId the author's UUID as a string
     * @return list of replies by that author
     */
    public List<Reply> findByAuthorId(String authorId) {
        return entityManager
                .createQuery("SELECT r FROM Reply r WHERE r.author.id = :authorId AND r.deleted = false", Reply.class)
                .setParameter("authorId", UUID.fromString(authorId))
                .getResultList();
    }
}
