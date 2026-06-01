package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.NewsArticleResponse;
import com.sem3_5.elections.service.NewsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing news endpoints.
 * 
 * @author Ali Bahadur
 */
@RestController
@RequestMapping("/news")
@RequiredArgsConstructor
@Tag(name = "News", description = "Dutch political news aggregated from NOS and NU.nl")
public class NewsController {

    private final NewsService newsService;

    /**
     * Returns the latest Dutch political news articles aggregated from NOS and NU.nl.
     *
     * @return list of news article responses
     */
    @GetMapping
    @Operation(summary = "Get latest Dutch political news articles")
    public ResponseEntity<List<NewsArticleResponse>> getLatestNews() {
        return ResponseEntity.ok(newsService.getLatestArticles());
    }
}
