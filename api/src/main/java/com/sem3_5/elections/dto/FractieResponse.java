package com.sem3_5.elections.dto;

/**
 * Response DTO carrying fractie (party group) data.
 * 
 * @author Ali Bahadur
 */
public record FractieResponse(
        String afkorting,
        String naamNL,
        String naamEN,
        int aantalZetels,
        Long aantalStemmen
) {}
