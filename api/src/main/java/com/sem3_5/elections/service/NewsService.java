package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.NewsArticleResponse;

import java.util.List;

/**
 * Service interface defining news aggregation operations.
 */
public interface NewsService {
    List<NewsArticleResponse> getLatestArticles();
}
