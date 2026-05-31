package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.AccountResponse;
import com.sem3_5.elections.dto.ChangePasswordRequest;
import com.sem3_5.elections.dto.UpdateAccountRequest;
import com.sem3_5.elections.dto.UpdateNotificationPrefsRequest;
import com.sem3_5.elections.dto.UpdateProfileColorRequest;
import com.sem3_5.elections.mapper.AccountMapper;
import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.security.JWToken;
import com.sem3_5.elections.service.AccountService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Handles the currently authenticated user's own profile: update, password change, and deletion.
 * 
 * @author Ali Bahadur
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/accounts/me")
@Tag(name = "My Account", description = "Endpoints for the currently authenticated user's profile")
public class MyAccountController {
    private final AccountService accountService;
    private final AccountMapper accountMapper;

    @PutMapping
    @Operation(summary = "Update the current user's name and email")
    public ResponseEntity<AccountResponse> updateMe(
            @Valid @RequestBody UpdateAccountRequest request,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        Account account = accountService.updateAccount(
                jwtInfo.getAccountId().toString(), request.getName(), request.getEmail());
        return ResponseEntity.ok(accountMapper.toResponse(account));
    }

    @PatchMapping(path = "avatar")
    @Operation(summary = "Update the current user's avatar URL")
    public ResponseEntity<AccountResponse> updateMyAvatar(
            @RequestBody Map<String, String> body,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        Account account = accountService.updateAvatarUrl(
                jwtInfo.getAccountId().toString(), body.get("avatarUrl"));
        return ResponseEntity.ok(accountMapper.toResponse(account));
    }

    @PatchMapping(path = "color")
    @Operation(summary = "Update the current user's profile color")
    public ResponseEntity<AccountResponse> updateMyColor(
            @Valid @RequestBody UpdateProfileColorRequest request,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        Account account = accountService.updateProfileColor(
                jwtInfo.getAccountId().toString(), request.getProfileColor());
        return ResponseEntity.ok(accountMapper.toResponse(account));
    }

    @PatchMapping(path = "notifications")
    @Operation(summary = "Update the current user's notification preferences")
    public ResponseEntity<AccountResponse> updateMyNotifications(
            @RequestBody UpdateNotificationPrefsRequest request,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        Account account = accountService.updateNotificationPrefs(jwtInfo.getAccountId().toString(), request);
        return ResponseEntity.ok(accountMapper.toResponse(account));
    }

    @PutMapping(path = "password")
    @Operation(summary = "Change the current user's password")
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        accountService.changePassword(
                jwtInfo.getAccountId().toString(), request.getCurrentPassword(), request.getNewPassword());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    @Operation(summary = "Delete the currently authenticated account")
    public ResponseEntity<Void> deleteMe(
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        accountService.deleteAccountById(jwtInfo.getAccountId().toString());
        return ResponseEntity.noContent().build();
    }
}
