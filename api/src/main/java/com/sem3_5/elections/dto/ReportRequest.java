package com.sem3_5.elections.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * Request DTO for report operations.
 */
/**
 * Request DTO for Report operations.
 */
@Getter
@Setter
public class ReportRequest {

    @NotBlank
    private String reason;

    /** When true, the reporter's identity is not stored */
    private boolean anonymous = false;
}
