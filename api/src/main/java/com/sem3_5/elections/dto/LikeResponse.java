package com.sem3_5.elections.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LikeResponse {
    private int likeCount;
    private boolean liked;
}
