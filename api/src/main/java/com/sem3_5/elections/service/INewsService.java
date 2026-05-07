package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.NewsArticleResponse;

import java.util.List;

public interface INewsService {
    List<NewsArticleResponse> getLatestArticles();
}
