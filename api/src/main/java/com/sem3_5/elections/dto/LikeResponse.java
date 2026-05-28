package com.sem3_5.elections.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Response DTO carrying like toggle data.
 * 
 * @author Ali Bahadur
 */
@Getter
@AllArgsConstructor
public class LikeResponse {
    private int likeCount;
    private boolean liked;
}
