package com.sem3_5.elections.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Response DTO carrying reply data.
 */
/**
 * Response DTO carrying Reply data.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReplyResponse {
    private Long id;
    private Long forumId;
    private Long parentReplyId;
    private AccountResponse author;
    private String content;
    private LocalDateTime dateCreated;
    private LocalDateTime dateUpdated;
    private int likeCount;
    @Setter private boolean likedByMe;
}
