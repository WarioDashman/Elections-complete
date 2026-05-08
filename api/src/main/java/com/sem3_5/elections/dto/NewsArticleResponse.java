package com.sem3_5.elections.dto;

public record NewsArticleResponse(
        String title,
        String url,
        String summary,
        String imageUrl,
        String publishedAt,
        String source
) {}
