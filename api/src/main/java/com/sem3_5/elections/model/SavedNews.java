package com.sem3_5.elections.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Embeddable value object representing a bookmarked news article.
 */
/**
 * JPA entity representing a SavedNews in the domain model.
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "url")
public class SavedNews {

    @Column(name = "news_url", length = 1000)
    private String url;

    @Column(name = "news_title", length = 500)
    private String title;

    @Column(name = "news_image_url", length = 1000)
    private String imageUrl;

    @Column(name = "news_source", length = 100)
    private String source;

    @Column(name = "news_published_at", length = 100)
    private String publishedAt;
}
