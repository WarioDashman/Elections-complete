package com.sem3_5.elections.service;

/**
 * Service interface for retrieving enriched information from Wikidata and Wikipedia.
 *
 * <p>Covers both political parties and individual candidates. Results are cached
 * in the database to avoid repeated external API calls on subsequent requests.</p>
 */
public interface WikidataService {

    /**
     * Returns Wikidata-enriched information for a Dutch political party.
     *
     * @param partyName the party name as it appears in the election XML (e.g. "D66")
     * @return enriched party info; never {@code null} — returns an empty info object when no match is found
     */
    WikidataPartyInfo getPartyInfo(String partyName);

    /**
     * Returns Wikidata-enriched information for a candidate by name.
     *
     * @param firstName the candidate's first name
     * @param lastName  the candidate's last name
     * @return enriched candidate info; never {@code null} — returns an empty info object when no match is found
     */
    WikidataCandidateInfo getCandidateInfo(String firstName, String lastName);
}
