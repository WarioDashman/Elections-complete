package com.sem3_5.elections.service;

import java.util.List;

/**
 * Record holding Wikidata-sourced biographical information for a candidate.
 */
/**
 * Service utility class for WikidataCandidateInfo.
 */
public record WikidataCandidateInfo(
        String description,
        String birthDate,
        String birthPlace,
        String nationality,
        String party,
        String partyStartYear,
        List<String> occupations,
        List<String> positionsHeld,
        String imageUrl,
        String wikipediaTitle,
        List<String> educatedAt,
        String twitterHandle,
        List<String> notableWorks,
        List<String> awards,
        String spouse,
        List<String> languages,
        String religion,
        String ethnicity,
        String height,
        String nickname
) {
    public static WikidataCandidateInfo empty() {
        return new WikidataCandidateInfo(
                null, null, null, null, null, null,
                List.of(), List.of(), null, null,
                List.of(), null, List.of(), List.of(),
                null, List.of(), null, null, null, null
        );
    }
}
