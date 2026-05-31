package com.sem3_5.elections.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Response DTO carrying bookmark toggle data.
 * 
 * @author Ali Bahadur
 */
@Getter
@AllArgsConstructor
public class BookmarkToggleResponse {
    private boolean bookmarked;
}
