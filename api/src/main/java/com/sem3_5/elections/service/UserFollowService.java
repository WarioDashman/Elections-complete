package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.AccountResponse;
import com.sem3_5.elections.dto.UserProfileResponse;

import java.util.List;
import java.util.UUID;

/**
 * Service interface defining user follow business operations.
 */
public interface UserFollowService {

    /**
     * Returns the public profile of the target user, with the {@code followedByMe} flag set
     * when a requester is provided.
     *
     * @param targetUserId the target user's UUID as a string
     * @param requesterId  the requesting user's UUID, or {@code null} if unauthenticated
     * @return the user's public profile, or {@code null} if not found
     */
    UserProfileResponse getProfile(String targetUserId, UUID requesterId);

    /**
     * Creates a follow relationship from the follower to the target user.
     *
     * @param followerId   the follower account's UUID
     * @param targetUserId the target user's UUID as a string
     * @return {@code true} if the follow was created, {@code false} if the target was not found
     *         or a user attempted to follow themselves
     */
    boolean follow(UUID followerId, String targetUserId);

    /**
     * Removes the follow relationship from the follower to the target user.
     *
     * @param followerId   the follower account's UUID
     * @param targetUserId the target user's UUID as a string
     */
    void unfollow(UUID followerId, String targetUserId);

    /**
     * Returns {@code true} if the follower is currently following the target user.
     *
     * @param followerId   the follower account's UUID
     * @param targetUserId the target user's UUID as a string
     * @return {@code true} if following
     */
    boolean isFollowing(UUID followerId, String targetUserId);

    /**
     * Returns the UUIDs of all accounts that follow the given user.
     *
     * @param accountId the followed user's UUID
     * @return list of follower account UUIDs
     */
    List<UUID> getFollowerIds(UUID accountId);

    /**
     * Returns account responses for all accounts that follow the given user.
     *
     * @param accountId the followed user's UUID
     * @return list of follower account responses
     */
    List<AccountResponse> getFollowers(UUID accountId);

    /**
     * Returns account responses for all accounts the given user follows.
     *
     * @param accountId the follower account's UUID
     * @return list of followed account responses
     */
    List<AccountResponse> getFollowing(UUID accountId);
}
