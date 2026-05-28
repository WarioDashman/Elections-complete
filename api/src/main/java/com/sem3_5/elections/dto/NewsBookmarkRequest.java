package com.sem3_5.elections.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Request DTO for news bookmark operations.
 */
/**
 * Request DTO for NewsBookmark operations.
 */
@Getter
@NoArgsConstructor
public class NewsBookmarkRequest {
    @NotBlank
    private String url;
    private String title;
    private String imageUrl;
    private String source;
    private String publishedAt;
}
