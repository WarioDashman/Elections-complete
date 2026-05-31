package com.sem3_5.elections.dto;

import java.util.List;

/**
 * Response DTO carrying a Tweede Kamer MP's full profile.
 */
/**
 * Response DTO carrying TkPersonProfile data.
 */
public record TkPersonProfileResponse(
        String persoonId,
        String voornamen,
        String achternaam,
        String fractielabel,
        List<TkCommitteeResponse> committees,
        List<TkNevenfunctieResponse> nevenfuncties
) {}
