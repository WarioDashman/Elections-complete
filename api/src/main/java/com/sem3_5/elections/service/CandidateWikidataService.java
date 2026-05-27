package com.sem3_5.elections.service;

/**
 * Service interface defining candidate Wikidata lookup operations.
 */
public interface CandidateWikidataService {
    WikidataCandidateInfo getCandidateInfo(String firstName, String lastName);
}
