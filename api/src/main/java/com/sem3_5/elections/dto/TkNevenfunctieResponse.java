package com.sem3_5.elections.dto;

/**
 * Response DTO carrying Tweede Kamer side-position (nevenfunctie) data.
 */
/**
 * Response DTO carrying TkNevenfunctie data.
 */
public record TkNevenfunctieResponse(
        String functie,
        String werkgever,
        String vergoedingSoort,
        String van,
        String totEnMet
) {}
