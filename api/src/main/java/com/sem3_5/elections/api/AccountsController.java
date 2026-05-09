package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.AccountResponse;
import com.sem3_5.elections.dto.ChangePasswordRequest;
import com.sem3_5.elections.dto.UpdateAccountRequest;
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

    @PutMapping(path = "me/password")
    @Operation(summary = "Change the current user's password")
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        accountService.changePassword(
                jwtInfo.getAccountId().toString(), request.getCurrentPassword(), request.getNewPassword());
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
}
