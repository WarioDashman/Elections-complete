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
/**
 * REST controller exposing UserProfile endpoints.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
@Tag(name = "User Profiles", description = "Public user profiles and user-to-user follow")
public class UserProfileController {

    private final UserFollowService userFollowService;

    /** Public profile — auth is optional (followedByMe only set when authenticated). */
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

    @PostMapping("/{id}/follow")
    @Operation(summary = "Follow a user")
    public ResponseEntity<Map<String, Object>> follow(
            @PathVariable String id,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {

        boolean ok = userFollowService.follow(jwtInfo.getAccountId(), id);
        if (!ok) throw new ResourceNotFoundException("User not found or cannot follow yourself.");
        return ResponseEntity.ok(Map.of("following", true));
    }

    @DeleteMapping("/{id}/follow")
    @Operation(summary = "Unfollow a user")
    public ResponseEntity<Map<String, Object>> unfollow(
            @PathVariable String id,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {

        userFollowService.unfollow(jwtInfo.getAccountId(), id);
        return ResponseEntity.ok(Map.of("following", false));
    }

    @GetMapping("/me/followers")
    @Operation(summary = "Get users who follow the current user")
    public ResponseEntity<List<AccountResponse>> getMyFollowers(
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        return ResponseEntity.ok(userFollowService.getFollowers(jwtInfo.getAccountId()));
    }

    @GetMapping("/me/following")
    @Operation(summary = "Get users the current user follows")
    public ResponseEntity<List<AccountResponse>> getMyFollowing(
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        return ResponseEntity.ok(userFollowService.getFollowing(jwtInfo.getAccountId()));
    }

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
