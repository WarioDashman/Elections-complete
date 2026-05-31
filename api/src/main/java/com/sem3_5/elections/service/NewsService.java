package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.NewsArticleResponse;

import java.util.List;

/**
 * Service interface defining news aggregation operations.
 */
public interface NewsService {

    /**
     * Returns the latest Dutch political news articles aggregated from NOS and NU.nl.
     *
     * @return list of news article responses
     */
    List<NewsArticleResponse> getLatestArticles();
}
