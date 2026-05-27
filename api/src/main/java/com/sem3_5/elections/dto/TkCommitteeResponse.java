package com.sem3_5.elections.dto;

/**
 * Response DTO carrying Tweede Kamer committee membership data.
 */
/**
 * Response DTO carrying TkCommittee data.
 */
public record TkCommitteeResponse(
        String naamNL,
        String afkorting,
        String functie
) {}
