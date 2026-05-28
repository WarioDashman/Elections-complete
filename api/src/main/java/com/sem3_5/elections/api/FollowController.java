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
 * REST controller exposing party follow/unfollow endpoints.
 * 
 * @author Ali Bahadur
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "Follow", description = "Follow/unfollow parties")
public class FollowController {

    private final PartyFollowService partyFollowService;

    @PostMapping("/parties/{electionId}/{partyId}/follow")
    @Operation(summary = "Follow a party")
    public ResponseEntity<Void> follow(
            @PathVariable String electionId,
            @PathVariable Long partyId,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        partyFollowService.follow(jwtInfo.getAccountId(), partyId, electionId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/parties/{electionId}/{partyId}/follow")
    @Operation(summary = "Unfollow a party")
    public ResponseEntity<Void> unfollow(
            @PathVariable String electionId,
            @PathVariable Long partyId,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        partyFollowService.unfollow(jwtInfo.getAccountId(), partyId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/parties/{electionId}/{partyId}/follow")
    @Operation(summary = "Check if the current user follows a party")
    public ResponseEntity<Boolean> isFollowing(
            @PathVariable String electionId,
            @PathVariable Long partyId,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        return ResponseEntity.ok(partyFollowService.isFollowing(jwtInfo.getAccountId(), partyId));
    }

    @GetMapping("/accounts/me/following")
    @Operation(summary = "Get IDs of all parties the current user follows")
    public ResponseEntity<List<Long>> getFollowing(
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        return ResponseEntity.ok(partyFollowService.getFollowedPartyIds(jwtInfo.getAccountId()));
    }
}
