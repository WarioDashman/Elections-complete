package com.sem3_5.elections.service;

import java.util.List;

/**
 * Record holding Wikidata-sourced information for a political party.
 */
/**
 * Service utility class for WikidataPartyInfo.
 */
public record WikidataPartyInfo(
        String logoUrl,
        String websiteUrl,
        String description,
        List<String> ideologies,
        String politicalPosition,
        Integer foundingYear,
        String leader,
        String headquarters,
        String wikipediaTitle,
        String historyText,
        String wikipediaUrl
) {
    public static WikidataPartyInfo empty() {
        return new WikidataPartyInfo(null, null, null, List.of(), null, null, null, null, null, null, null);
    }
}
