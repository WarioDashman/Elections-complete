package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.AccountResponse;
import com.sem3_5.elections.dto.ForumResponse;
import com.sem3_5.elections.dto.UserProfileResponse;
import com.sem3_5.elections.mapper.AccountMapper;
import com.sem3_5.elections.mapper.ForumMapper;
import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.model.Forum;
import com.sem3_5.elections.model.Reply;
import com.sem3_5.elections.model.UserFollow;
import com.sem3_5.elections.repository.AccountRepository;
import com.sem3_5.elections.repository.ForumRepository;
import com.sem3_5.elections.repository.ReplyRepository;
import com.sem3_5.elections.repository.UserFollowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Implementation of {@link UserFollowService} providing user follow business logic.
 */
/**
 * Implementation of {@link UserFollowService} providing UserFollow business logic.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class UserFollowServiceImpl implements UserFollowService {

    private final UserFollowRepository userFollowRepository;
    private final AccountRepository accountRepository;
    private final ForumRepository forumRepository;
    private final ReplyRepository replyRepository;
    private final ForumMapper forumMapper;
    private final AccountMapper accountMapper;

    public UserProfileResponse getProfile(String targetUserId, UUID requesterId) {
        Account target = accountRepository.findById(targetUserId);
        if (target == null) return null;

        List<Forum> forums = forumRepository.findAll().stream()
                .filter(f -> !f.isDeleted()
                        && f.getAuthor() != null
                        && f.getAuthor().getId().toString().equals(targetUserId))
                .sorted(Comparator.comparing(Forum::getDateCreated).reversed())
                .toList();

        List<Reply> replies = replyRepository.findByAuthorId(targetUserId);

        int totalForumLikes = forums.stream().mapToInt(f -> f.getLikedBy().size()).sum();
        int totalReplyLikes = replies.stream().mapToInt(r -> r.getLikedBy().size()).sum();

        long followerCount = userFollowRepository.countFollowers(target.getId());
        long followingCount = userFollowRepository.countFollowing(target.getId());
        boolean followedByMe = requesterId != null
                && userFollowRepository.existsByFollowerIdAndFollowingId(requesterId, target.getId());

        List<ForumResponse> recentForums = forums.stream()
                .limit(6)
                .map(forumMapper::toResponse)
                .toList();

        return UserProfileResponse.builder()
                .id(target.getId().toString())
                .name(target.getName())
                .profileColor(target.getProfileColor())
                .avatarUrl(target.getAvatarUrl())
                .memberSince(target.getDateCreated())
                .forumCount(forums.size())
                .totalLikesReceived(totalForumLikes)
                .totalReplyLikesReceived(totalReplyLikes)
                .replyCount(replies.size())
                .followerCount(followerCount)
                .followingCount(followingCount)
                .followedByMe(followedByMe)
                .recentForums(recentForums)
                .build();
    }

    public boolean follow(UUID followerId, String targetUserId) {
        Account follower = accountRepository.findById(followerId.toString());
        Account following = accountRepository.findById(targetUserId);
        if (follower == null || following == null) return false;
        if (follower.getId().equals(following.getId())) return false; // can't follow yourself
        if (userFollowRepository.existsByFollowerIdAndFollowingId(followerId, following.getId())) return true;
        UserFollow follow = new UserFollow();
        follow.setFollower(follower);
        follow.setFollowing(following);
        userFollowRepository.save(follow);
        return true;
    }

    public void unfollow(UUID followerId, String targetUserId) {
        Account following = accountRepository.findById(targetUserId);
        if (following == null) return;
        userFollowRepository.deleteByFollowerIdAndFollowingId(followerId, following.getId());
    }

    public boolean isFollowing(UUID followerId, String targetUserId) {
        Account following = accountRepository.findById(targetUserId);
        if (following == null) return false;
        return userFollowRepository.existsByFollowerIdAndFollowingId(followerId, following.getId());
    }

    /** Returns UUIDs of all users who follow the given account (used for notifications). */
    public List<UUID> getFollowerIds(UUID accountId) {
        return userFollowRepository.findFollowerIds(accountId);
    }

    /** Returns full account summaries for users following the given account. */
    public List<AccountResponse> getFollowers(UUID accountId) {
        return userFollowRepository.findFollowerIds(accountId).stream()
                .map(id -> accountRepository.findById(id.toString()))
                .filter(a -> a != null)
                .map(accountMapper::toResponse)
                .toList();
    }

    /** Returns full account summaries for users the given account follows. */
    public List<AccountResponse> getFollowing(UUID accountId) {
        return userFollowRepository.findFollowingIds(accountId).stream()
                .map(id -> accountRepository.findById(id.toString()))
                .filter(a -> a != null)
                .map(accountMapper::toResponse)
                .toList();
    }
}
