package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.AccountResponse;
import com.sem3_5.elections.dto.UserProfileResponse;
import com.sem3_5.elections.exceptions.ResourceNotFoundException;
import com.sem3_5.elections.security.JWToken;
import com.sem3_5.elections.service.UserFollowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST controller exposing user profile endpoints.
 * 
 * @author Ali Bahadur
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
@Tag(name = "User Profiles", description = "Public user profiles and user-to-user follow")
public class UserProfileController {

    private final UserFollowService userFollowService;

    /**
     * Returns the public profile of a user. Authentication is optional; the
     * {@code followedByMe} field is only populated when the caller is authenticated.
     *
     * @param id      the target user's string UUID
     * @param jwtInfo the JWT of the requesting user, or {@code null} if unauthenticated
     * @return the user's public profile, or 404 if not found
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get a user's public profile")
    public ResponseEntity<UserProfileResponse> getProfile(
            @PathVariable String id,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME, required = false) JWToken jwtInfo) {

        UUID requesterId = jwtInfo != null ? jwtInfo.getAccountId() : null;
        UserProfileResponse profile = userFollowService.getProfile(id, requesterId);
        if (profile == null) throw new ResourceNotFoundException("User not found: " + id);
        return ResponseEntity.ok(profile);
    }

    /**
     * Follows the specified user on behalf of the authenticated user.
     *
     * @param id      the target user's string UUID
     * @param jwtInfo the JWT of the authenticated user
     * @return {@code {"following": true}}, or 404 if the target user was not found or the
     *         caller attempted to follow themselves
     */
    @PostMapping("/{id}/follow")
    @Operation(summary = "Follow a user")
    public ResponseEntity<Map<String, Object>> follow(
            @PathVariable String id,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {

        boolean ok = userFollowService.follow(jwtInfo.getAccountId(), id);
        if (!ok) throw new ResourceNotFoundException("User not found or cannot follow yourself.");
        return ResponseEntity.ok(Map.of("following", true));
    }

    /**
     * Unfollows the specified user on behalf of the authenticated user.
     *
     * @param id      the target user's string UUID
     * @param jwtInfo the JWT of the authenticated user
     * @return {@code {"following": false}}
     */
    @DeleteMapping("/{id}/follow")
    @Operation(summary = "Unfollow a user")
    public ResponseEntity<Map<String, Object>> unfollow(
            @PathVariable String id,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {

        userFollowService.unfollow(jwtInfo.getAccountId(), id);
        return ResponseEntity.ok(Map.of("following", false));
    }

    /**
     * Returns the list of accounts that follow the authenticated user.
     *
     * @param jwtInfo the JWT of the authenticated user
     * @return list of follower account summaries
     */
    @GetMapping("/me/followers")
    @Operation(summary = "Get users who follow the current user")
    public ResponseEntity<List<AccountResponse>> getMyFollowers(
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        return ResponseEntity.ok(userFollowService.getFollowers(jwtInfo.getAccountId()));
    }

    /**
     * Returns the list of accounts that the authenticated user is following.
     *
     * @param jwtInfo the JWT of the authenticated user
     * @return list of followed account summaries
     */
    @GetMapping("/me/following")
    @Operation(summary = "Get users the current user follows")
    public ResponseEntity<List<AccountResponse>> getMyFollowing(
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        return ResponseEntity.ok(userFollowService.getFollowing(jwtInfo.getAccountId()));
    }

    /**
     * Checks whether the authenticated user is currently following the specified user.
     * Returns {@code {"following": false}} when the caller is unauthenticated.
     *
     * @param id      the target user's string UUID
     * @param jwtInfo the JWT of the requesting user, or {@code null} if unauthenticated
     * @return {@code {"following": true|false}}
     */
    @GetMapping("/{id}/follow")
    @Operation(summary = "Check if the current user follows a specific user")
    public ResponseEntity<Map<String, Boolean>> isFollowing(
            @PathVariable String id,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME, required = false) JWToken jwtInfo) {

        if (jwtInfo == null) return ResponseEntity.ok(Map.of("following", false));
        boolean following = userFollowService.isFollowing(jwtInfo.getAccountId(), id);
        return ResponseEntity.ok(Map.of("following", following));
    }
}
