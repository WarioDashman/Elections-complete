package com.sem3_5.elections.service;

/**
 * Service interface defining Wikidata party lookup operations.
 */
public interface WikidataService {
    WikidataPartyInfo getPartyInfo(String partyName);
}
