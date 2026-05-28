package com.sem3_5.elections.dto;

/**
 * Lightweight DTO exposing a party's stance on a single voting-guide question.
 */
/**
 * Data transfer object for PartyPosition.
 */
public record PartyPositionDto(Long questionId, String partyName, String position) {}
