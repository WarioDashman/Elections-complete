package com.sem3_5.elections.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Response DTO carrying forum data.
 * 
 * @author Ali Bahadur
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ForumResponse {
    private Long id;
    private String title;
    private String description;
    private String type;
    private String electionId;
    private Long partyId;
    private AccountResponse author;
    private LocalDateTime dateCreated;
    private int replyCount;
    private long viewCount;
    private int likeCount;
    @Setter private boolean likedByMe;
}
