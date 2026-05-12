package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.WikidataPartyCache;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WikidataPartyCacheRepository extends JpaRepository<WikidataPartyCache, String> {
    boolean existsByWikidataFetchedTrue();
}
