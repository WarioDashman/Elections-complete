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
 * REST controller exposing endpoints for managing the current user's bookmarks.
 *
 * <p>Endpoints in this controller require authentication and operate on the current user's bookmarks, which are stored as lists of forum IDs and news article IDs in the Account entity.</p>
 *
 * @author Ali Bahadur
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/accounts/me/bookmarks")
@Tag(name = "Bookmarks", description = "Endpoints for managing the current user's bookmarks")
public class BookmarkController {
    private final AccountService accountService;

    /**
     * Returns the current user's bookmarked forum IDs and saved news articles.
     *
     * @param jwtInfo the JWT token information extracted from the request
     * @return the current user's bookmarks
     */
    @GetMapping
    @Operation(summary = "Get bookmarked forum IDs and saved news articles")
    public ResponseEntity<MyBookmarksResponse> getMyBookmarks(
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        return ResponseEntity.ok(accountService.getMyBookmarks(jwtInfo.getAccountId().toString()));
    }

    /**
     * Toggles a forum bookmark for the current user. If the forum is already bookmarked, it will be removed from the bookmarks. If it is not bookmarked, it will be added.
     *
     * @param forumId the ID of the forum to toggle bookmark for
     * @param jwtInfo the JWT token information extracted from the request
     * @return the updated bookmark toggle response indicating whether the forum is now bookmarked or not
     */
    @PostMapping(path = "forums/{forumId}")
    @Operation(summary = "Toggle bookmark on a forum")
    public ResponseEntity<BookmarkToggleResponse> toggleForumBookmark(
            @PathVariable Long forumId,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        return ResponseEntity.ok(accountService.toggleForumBookmark(jwtInfo.getAccountId().toString(), forumId));
    }

    /**
     * Toggles a news article bookmark for the current user. If the news article is already bookmarked, it will be removed from the bookmarks. If it is not bookmarked, it will be added.
     *
     * @param request the request containing the ID of the news article to toggle bookmark for
     * @param jwtInfo the JWT token information extracted from the request
     * @return the updated bookmark toggle response indicating whether the news article is now bookmarked or not
     */
    @PostMapping(path = "news")
    @Operation(summary = "Toggle bookmark on a news article")
    public ResponseEntity<BookmarkToggleResponse> toggleNewsBookmark(
            @Valid @RequestBody NewsBookmarkRequest request,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        return ResponseEntity.ok(accountService.toggleNewsBookmark(jwtInfo.getAccountId().toString(), request));
    }
}
