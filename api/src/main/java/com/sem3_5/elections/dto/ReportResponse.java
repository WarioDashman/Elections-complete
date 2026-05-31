package com.sem3_5.elections.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Response DTO carrying report data.
 */
/**
 * Response DTO carrying Report data.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReportResponse {

    private Long id;
    private Long forumId;
    private Long replyId;
    private String reporterName;   // null when reported anonymously
    private String reason;
    private boolean anonymous;
    private LocalDateTime createdAt;
}
