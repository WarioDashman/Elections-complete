package com.sem3_5.elections.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.sem3_5.elections.model.Forum;

import jakarta.persistence.TypedQuery;

/**
 * Repository for Forum persistence, providing JPQL query methods.
 */
@Repository
@Transactional
public class ForumRepository extends EntityRepository<Forum> {
    public ForumRepository() {
        super(Forum.class);
    }

    // Forum uses Long as its id type, so we parse the String path variable to Long
    @Override
    public Forum findById(String id) {
        return entityManager.find(Forum.class, Long.valueOf(id));
    }

    /**
     * Returns a filtered, sorted page of forums.
     */
    public List<Forum> findPaged(String search, String type, UUID authorId,
                                  String electionId, String sort, Pageable pageable) {
        String jpql = buildBaseQuery(search, type, authorId, electionId, "SELECT f FROM Forum f", sort);
        TypedQuery<Forum> query = entityManager.createQuery(jpql, Forum.class);
        bindParams(query, search, type, authorId, electionId);
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());
        return query.getResultList();
    }

    /**
     * Returns the total count for the same filter (used to compute totalPages).
     */
    public long countFiltered(String search, String type, UUID authorId, String electionId) {
        String jpql = buildBaseQuery(search, type, authorId, electionId, "SELECT COUNT(f) FROM Forum f", null);
        TypedQuery<Long> query = entityManager.createQuery(jpql, Long.class);
        bindParams(query, search, type, authorId, electionId);
        return query.getSingleResult();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private String buildBaseQuery(String search, String type, UUID authorId,
                                   String electionId, String select, String sort) {
        StringBuilder q = new StringBuilder(select)
                .append(" WHERE f.deleted = false AND f.reported < 4");

        if (search != null && !search.isBlank())
            q.append(" AND (LOWER(f.title) LIKE :search OR LOWER(f.description) LIKE :search)");
        if (type != null && !type.isBlank())
            q.append(" AND f.type = :type");
        if (authorId != null)
            q.append(" AND f.author.id = :authorId");
        if (electionId != null && !electionId.isBlank())
            q.append(" AND f.election.id = :electionId");

        if (sort != null && select.startsWith("SELECT f")) {
            q.append(switch (sort) {
                case "replies" -> " ORDER BY SIZE(f.replies) DESC";
                case "likes"   -> " ORDER BY SIZE(f.likedBy) DESC";
                default        -> " ORDER BY f.dateCreated DESC";
            });
        }

        return q.toString();
    }

    private void bindParams(TypedQuery<?> query, String search, String type,
                             UUID authorId, String electionId) {
        if (search != null && !search.isBlank())
            query.setParameter("search", "%" + search.toLowerCase() + "%");
        if (type != null && !type.isBlank())
            query.setParameter("type", type);
        if (authorId != null)
            query.setParameter("authorId", authorId);
        if (electionId != null && !electionId.isBlank())
            query.setParameter("electionId", electionId);
    }
}
