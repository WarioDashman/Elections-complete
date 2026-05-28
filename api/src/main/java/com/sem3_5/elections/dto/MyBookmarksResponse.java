package com.sem3_5.elections.dto;

import com.sem3_5.elections.model.SavedNews;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Set;

/**
 * Response DTO carrying the current user's bookmarked forums and news articles.
 */
/**
 * Response DTO carrying MyBookmarks data.
 */
@Getter
@AllArgsConstructor
public class MyBookmarksResponse {
    private Set<Long> forumIds;
    private Set<SavedNews> news;
}
