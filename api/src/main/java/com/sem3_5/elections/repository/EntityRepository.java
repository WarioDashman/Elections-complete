package com.sem3_5.elections.repository;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.transaction.annotation.Transactional;
/**
 * A generic repository class for managing entities.
 *
 * @param <Entity> The type of entity this repository manages.
 */
/**
 * Generic base repository providing common JPQL query operations.
 */
@Transactional
public abstract class EntityRepository<Entity> {
    /** The entity manager */
    @PersistenceContext
    protected EntityManager entityManager;

    /** The entity class */
    private Class<Entity> entityClass;

    /**
     * Constructor initializing the repository for a specific entity class.
     *
     * @param entityClass The class of the entity this repository manages.
     */
    protected EntityRepository(Class<Entity> entityClass) {
        this.entityClass = entityClass;
    }

    /**
     * Retrieve all entities.
     *
     * @return A list of all entities.
     */
    public List<Entity> findAll() {
        String queryString = String.format("SELECT e FROM %s e", entityClass.getSimpleName());

        TypedQuery<Entity> query = entityManager.createQuery(queryString, entityClass);

        return query.getResultList();
    }

    /**
     * Find an entity by its unique identifier.
     *
     * @param id The unique identifier of the entity.
     * @return The entity with the specified id, or null if not found.
     */
    public Entity findById(String id) {
        return entityManager.find(entityClass, id);
    }

    /**
     * Save an entity. If the entity already exists, it will be updated.
     *
     * @param entity The entity to save.
     * @return The saved entity.
     */
    public Entity save(Entity entity) {
        return entityManager.merge(entity);
    }

    /**
     * Count all entities.
     *
     * @return The total number of entities.
     */
    public long count() {
        String queryString = String.format("SELECT COUNT(e) FROM %s e", entityClass.getSimpleName());
        return entityManager.createQuery(queryString, Long.class).getSingleResult();
    }

    /**
     * Save a list of entities.
     *
     * @param entities The entities to save.
     * @return The saved entities.
     */
    public List<Entity> saveAll(List<Entity> entities) {
        List<Entity> saved = new ArrayList<>();
        for (Entity entity : entities) {
            saved.add(save(entity));
        }
        return saved;
    }

    /**
     * Check whether an entity with the given identifier exists.
     *
     * @param id The unique identifier to check.
     * @return true if an entity with the given id exists, false otherwise.
     */
    public boolean existsById(String id) {
        return findById(id) != null;
    }

    /**
     * Delete an entity by its unique identifier.
     *
     * @param id The unique identifier of the entity to delete.
     * @return The deleted entity, or null if not found.
     */
    public Entity deleteById(String id) {
        Entity entity = findById(id);

        if (entity != null) {
            entityManager.remove(entity);
        }

        return entity;
    }
}