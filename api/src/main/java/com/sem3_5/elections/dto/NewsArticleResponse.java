package com.sem3_5.elections.dto;

/**
 * Response DTO carrying news article data.
 */
/**
 * Response DTO carrying NewsArticle data.
 */
public record NewsArticleResponse(
        String title,
        String url,
        String summary,
        String imageUrl,
        String publishedAt,
        String source
) {}
