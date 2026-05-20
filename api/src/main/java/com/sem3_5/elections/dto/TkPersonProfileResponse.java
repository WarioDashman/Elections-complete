package com.sem3_5.elections.dto;

import java.util.List;

public record TkPersonProfileResponse(
        String persoonId,
        String voornamen,
        String achternaam,
        String fractielabel,
        List<TkCommitteeResponse> committees,
        List<TkNevenfunctieResponse> nevenfuncties
) {}
