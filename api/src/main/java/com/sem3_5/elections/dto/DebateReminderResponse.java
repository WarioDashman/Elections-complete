package com.sem3_5.elections.dto;

import java.time.LocalDate;

/**
 * Response DTO for a debate reminder.
 */
public record DebateReminderResponse(
        String debateId,
        String debateTitle,
        LocalDate debateDate,
        String debateTime
) {}
