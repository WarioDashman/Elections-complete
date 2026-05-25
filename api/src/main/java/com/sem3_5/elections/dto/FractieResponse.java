package com.sem3_5.elections.dto;

public record FractieResponse(
        String afkorting,
        String naamNL,
        String naamEN,
        int aantalZetels,
        Long aantalStemmen
) {}
