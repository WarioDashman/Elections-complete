package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.AccountResponse;
import com.sem3_5.elections.dto.BookmarkToggleResponse;
import com.sem3_5.elections.dto.ChangePasswordRequest;
import com.sem3_5.elections.dto.MyBookmarksResponse;
import com.sem3_5.elections.dto.NewsBookmarkRequest;
import com.sem3_5.elections.dto.UpdateAccountRequest;
import com.sem3_5.elections.dto.UpdateAvatarRequest;
import com.sem3_5.elections.dto.UpdateNotificationPrefsRequest;
import com.sem3_5.elections.dto.UpdateProfileColorRequest;
import com.sem3_5.elections.exceptions.*;
import com.sem3_5.elections.mapper.AccountMapper;
import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.security.JWToken;
import com.sem3_5.elections.service.IAccountService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/accounts")
@Tag(name = "Accounts", description = "Endpoints for managing user accounts")
public class AccountsController {
    private final IAccountService accountService;
    private final AccountMapper accountMapper;

    @GetMapping(path = "", produces = "application/json")
    @Operation(summary = "Get all accounts")
    public ResponseEntity<List<AccountResponse>> getAllAccounts() {
        return ResponseEntity.ok(accountMapper.toResponseList(accountService.getAllAccounts()));
    }

    @GetMapping(path = "{id}", produces = "application/json")
    @Operation(summary = "Get account by ID")
    public ResponseEntity<AccountResponse> getOneAccount(@PathVariable() String id) {
        Account account = accountService.getAccountById(id);

        if (account == null) {
            throw new ResourceNotFoundException("Cannot provide an account with id="+id);
        }

        return ResponseEntity.ok().body(accountMapper.toResponse(account));
    }

    @PutMapping(path = "me")
    @Operation(summary = "Update the current user's name and email")
    public ResponseEntity<AccountResponse> updateMe(
            @Valid @RequestBody UpdateAccountRequest request,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        Account account = accountService.updateAccount(
                jwtInfo.getAccountId().toString(), request.getName(), request.getEmail());
        return ResponseEntity.ok(accountMapper.toResponse(account));
    }

    @PatchMapping(path = "me/avatar")
    @Operation(summary = "Update the current user's avatar URL")
    public ResponseEntity<AccountResponse> updateMyAvatar(
            @Valid @RequestBody UpdateAvatarRequest request,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        Account account = accountService.updateAvatarUrl(
                jwtInfo.getAccountId().toString(), request.getAvatarUrl());
        return ResponseEntity.ok(accountMapper.toResponse(account));
    }

    @PatchMapping(path = "me/color")
    @Operation(summary = "Update the current user's profile color")
    public ResponseEntity<AccountResponse> updateMyColor(
            @Valid @RequestBody UpdateProfileColorRequest request,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        Account account = accountService.updateProfileColor(
                jwtInfo.getAccountId().toString(), request.getProfileColor());
        return ResponseEntity.ok(accountMapper.toResponse(account));
    }

    @PatchMapping(path = "me/notifications")
    @Operation(summary = "Update the current user's notification preferences")
    public ResponseEntity<AccountResponse> updateMyNotifications(
            @RequestBody UpdateNotificationPrefsRequest request,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        Account account = accountService.updateNotificationPrefs(jwtInfo.getAccountId().toString(), request);
        return ResponseEntity.ok(accountMapper.toResponse(account));
    }

    @PutMapping(path = "me/password")
    @Operation(summary = "Change the current user's password")
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        accountService.changePassword(
                jwtInfo.getAccountId().toString(), request.getCurrentPassword(), request.getNewPassword());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping(path = "me")
    @Operation(summary = "Delete the currently authenticated account")
    public ResponseEntity<Void> deleteMe(
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        accountService.deleteAccountById(jwtInfo.getAccountId().toString());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping(path = "{id}")
    @Operation(summary = "Delete account by ID", description = "Requires admin role")
    public ResponseEntity<AccountResponse> deleteOneAccount(@PathVariable() String id,
       @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {

        if (jwtInfo == null || !jwtInfo.isAdmin()) {
            throw new UnAuthorizedException(
                    "Admin role is required to remove an account");
        }
        Account account = accountService.deleteAccountById(id);

        if (account == null) {
            throw new ResourceNotFoundException("Cannot delete an account with id="+id);
        }

        return ResponseEntity.ok().body(accountMapper.toResponse(account));
    }

    @GetMapping(path = "me/bookmarks")
    @Operation(summary = "Get bookmarked forum IDs and saved news articles")
    public ResponseEntity<MyBookmarksResponse> getMyBookmarks(
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        return ResponseEntity.ok(accountService.getMyBookmarks(jwtInfo.getAccountId().toString()));
    }

    @PostMapping(path = "me/bookmarks/forums/{forumId}")
    @Operation(summary = "Toggle bookmark on a forum")
    public ResponseEntity<BookmarkToggleResponse> toggleForumBookmark(
            @PathVariable Long forumId,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        return ResponseEntity.ok(accountService.toggleForumBookmark(jwtInfo.getAccountId().toString(), forumId));
    }

    @PostMapping(path = "me/bookmarks/news")
    @Operation(summary = "Toggle bookmark on a news article")
    public ResponseEntity<BookmarkToggleResponse> toggleNewsBookmark(
            @jakarta.validation.Valid @RequestBody NewsBookmarkRequest request,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        return ResponseEntity.ok(accountService.toggleNewsBookmark(jwtInfo.getAccountId().toString(), request));
    }
}
