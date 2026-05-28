package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.BookmarkToggleResponse;
import com.sem3_5.elections.dto.MyBookmarksResponse;
import com.sem3_5.elections.dto.NewsBookmarkRequest;
import com.sem3_5.elections.security.JWToken;
import com.sem3_5.elections.service.AccountService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Handles bookmarking of forums and news articles for the authenticated user.
 * 
 * @author Ali Bahadur
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/accounts/me/bookmarks")
@Tag(name = "Bookmarks", description = "Endpoints for managing the current user's bookmarks")
public class BookmarkController {
    private final AccountService accountService;

    @GetMapping
    @Operation(summary = "Get bookmarked forum IDs and saved news articles")
    public ResponseEntity<MyBookmarksResponse> getMyBookmarks(
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        return ResponseEntity.ok(accountService.getMyBookmarks(jwtInfo.getAccountId().toString()));
    }

    @PostMapping(path = "forums/{forumId}")
    @Operation(summary = "Toggle bookmark on a forum")
    public ResponseEntity<BookmarkToggleResponse> toggleForumBookmark(
            @PathVariable Long forumId,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        return ResponseEntity.ok(accountService.toggleForumBookmark(jwtInfo.getAccountId().toString(), forumId));
    }

    @PostMapping(path = "news")
    @Operation(summary = "Toggle bookmark on a news article")
    public ResponseEntity<BookmarkToggleResponse> toggleNewsBookmark(
            @Valid @RequestBody NewsBookmarkRequest request,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        return ResponseEntity.ok(accountService.toggleNewsBookmark(jwtInfo.getAccountId().toString(), request));
    }
}
