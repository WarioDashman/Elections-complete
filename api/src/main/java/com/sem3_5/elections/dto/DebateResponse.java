package com.sem3_5.elections.dto;

/**
 * Response DTO carrying debate data.
 * 
 * @author Ali Bahadur
 */
public record DebateResponse(
        String id,
        String title,
        String date,
        String time,
        String endTime,
        String location,
        String type,
        String tweedekamerUrl
) {}
