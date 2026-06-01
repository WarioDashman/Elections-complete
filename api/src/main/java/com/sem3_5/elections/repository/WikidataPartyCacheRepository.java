package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.WikidataPartyCache;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Repository for WikidataPartyCache persistence, providing JPQL query methods.
 */
@Repository
@Transactional
public class WikidataPartyCacheRepository extends EntityRepository<WikidataPartyCache> {

    public WikidataPartyCacheRepository() {
        super(WikidataPartyCache.class);
    }

    /**
     * Returns {@code true} if at least one cache entry has been fetched from Wikidata.
     * Used to determine whether the initial Wikidata fetch has already been performed.
     *
     * @return {@code true} if any entry has {@code wikidataFetched = true}
     */
    public boolean existsByWikidataFetchedTrue() {
        return Boolean.TRUE.equals(
            entityManager.createQuery(
                "SELECT COUNT(e) > 0 FROM WikidataPartyCache e WHERE e.wikidataFetched = true",
                Boolean.class
            ).getSingleResult()
        );
    }
}
