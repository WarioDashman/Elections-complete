package com.sem3_5.elections.api;

import com.sem3_5.elections.security.JWToken;
import com.sem3_5.elections.service.PartyFollowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller exposing endpoints for following and unfollowing parties.
 *
 * <p>Endpoints in this controller require authentication and allow users to follow or unfollow parties, check if they are following a specific party, and retrieve a list of all parties they are currently following.</p>
 *
 * @author Ali Bahadur
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "Follow", description = "Follow/unfollow parties")
public class FollowController {

    private final PartyFollowService partyFollowService;

    /**
     * Follows a party for the current user.
     *
     * @param electionId the ID of the election the party belongs to
     * @param partyId the ID of the party to follow
     * @param jwtInfo the JWT token information extracted from the request
     * @return an empty response with status 200 OK
     */
    @PostMapping("/parties/{electionId}/{partyId}/follow")
    @Operation(summary = "Follow a party")
    public ResponseEntity<Void> follow(
            @PathVariable String electionId,
            @PathVariable Long partyId,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        partyFollowService.follow(jwtInfo.getAccountId(), partyId, electionId);
        return ResponseEntity.ok().build();
    }

    /**
     * Unfollows a party for the current user.
     *
     * @param electionId the ID of the election the party belongs to
     * @param partyId the ID of the party to unfollow
     * @param jwtInfo the JWT token information extracted from the request
     * @return an empty response with status 200 OK
     */
    @DeleteMapping("/parties/{electionId}/{partyId}/follow")
    @Operation(summary = "Unfollow a party")
    public ResponseEntity<Void> unfollow(
            @PathVariable String electionId,
            @PathVariable Long partyId,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        partyFollowService.unfollow(jwtInfo.getAccountId(), partyId);
        return ResponseEntity.ok().build();
    }

    /**
     * Checks if the current user follows a specific party.
     *
     * @param electionId the ID of the election the party belongs to
     * @param partyId the ID of the party to check
     * @param jwtInfo the JWT token information extracted from the request
     * @return a boolean indicating whether the current user follows the party
     */
    @GetMapping("/parties/{electionId}/{partyId}/follow")
    @Operation(summary = "Check if the current user follows a party")
    public ResponseEntity<Boolean> isFollowing(
            @PathVariable String electionId,
            @PathVariable Long partyId,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        return ResponseEntity.ok(partyFollowService.isFollowing(jwtInfo.getAccountId(), partyId));
    }

    /**
     * Retrieves a list of all party IDs that the current user follows.
     *
     * @param jwtInfo the JWT token information extracted from the request
     * @return a list of party IDs that the current user follows
     */
    @GetMapping("/accounts/me/following")
    @Operation(summary = "Get IDs of all parties the current user follows")
    public ResponseEntity<List<Long>> getFollowing(
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        return ResponseEntity.ok(partyFollowService.getFollowedPartyIds(jwtInfo.getAccountId()));
    }
}
