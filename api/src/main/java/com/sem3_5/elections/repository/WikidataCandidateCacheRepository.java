package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.WikidataCandidateCache;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WikidataCandidateCacheRepository extends JpaRepository<WikidataCandidateCache, String> {
}
