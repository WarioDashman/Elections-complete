package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.AccountResponse;
import com.sem3_5.elections.dto.UserProfileResponse;

import java.util.List;
import java.util.UUID;

/**
 * Service interface defining user follow business operations.
 */
public interface UserFollowService {
    UserProfileResponse getProfile(String targetUserId, UUID requesterId);
    boolean follow(UUID followerId, String targetUserId);
    void unfollow(UUID followerId, String targetUserId);
    boolean isFollowing(UUID followerId, String targetUserId);
    List<UUID> getFollowerIds(UUID accountId);
    List<AccountResponse> getFollowers(UUID accountId);
    List<AccountResponse> getFollowing(UUID accountId);
}
