package com.sem3_5.elections.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Request DTO for setting a debate reminder.
 */
@Getter
@Setter
@NoArgsConstructor
public class DebateReminderRequest {

    @NotBlank
    private String debateId;

    @NotBlank
    private String debateTitle;

    @NotNull
    private LocalDate debateDate;

    private String debateTime;
}
