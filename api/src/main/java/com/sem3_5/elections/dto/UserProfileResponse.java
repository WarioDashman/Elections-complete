package com.sem3_5.elections.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO carrying a user's public profile data.
 */
/**
 * Response DTO carrying UserProfile data.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponse {
    private String id;
    private String name;
    private String profileColor;
    private String avatarUrl;
    private LocalDateTime memberSince;

    /** Total forums this user has created (non-deleted). */
    private int forumCount;

    /** Total likes received across all of this user's forums. */
    private int totalLikesReceived;

    /** Total likes received across all of this user's replies. */
    private int totalReplyLikesReceived;

    /** Total replies this user has posted. */
    private int replyCount;

    /** Number of users following this profile. */
    private long followerCount;

    /** Number of users this profile follows. */
    private long followingCount;

    /** Whether the currently authenticated user follows this profile. */
    private boolean followedByMe;

    /** The most recent forums created by this user (up to 6). */
    private List<ForumResponse> recentForums;
}
