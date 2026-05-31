package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.PartyPosition;
import org.springframework.stereotype.Repository;

/**
 * Repository for PartyPosition persistence, providing JPQL query methods.
 */
/**
 * Repository for PartyPosition persistence, providing JPQL query methods.
 */
@Repository
public class PartyPositionRepository extends EntityRepository<PartyPosition> {
    public PartyPositionRepository() {
        super(PartyPosition.class);
    }
}
