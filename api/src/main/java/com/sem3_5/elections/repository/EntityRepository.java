package com.sem3_5.elections.repository;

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