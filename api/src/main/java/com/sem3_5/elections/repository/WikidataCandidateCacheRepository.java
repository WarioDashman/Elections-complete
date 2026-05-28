package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.WikidataCandidateCache;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Repository for WikidataCandidateCache persistence, providing JPQL query methods.
 */
/**
 * Repository for WikidataCandidateCache persistence, providing JPQL query methods.
 */
@Repository
@Transactional
public class WikidataCandidateCacheRepository extends EntityRepository<WikidataCandidateCache> {

    public WikidataCandidateCacheRepository() {
        super(WikidataCandidateCache.class);
    }
}
