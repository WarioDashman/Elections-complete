package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.AccountResponse;
import com.sem3_5.elections.exceptions.ResourceNotFoundException;
import com.sem3_5.elections.mapper.AccountMapper;
import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.security.JWToken;
import com.sem3_5.elections.service.AccountService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Handles admin-level account operations: listing and deleting accounts by ID.
 * 
 * @author Ali Bahadur
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/accounts")
@Tag(name = "Accounts", description = "Admin endpoints for managing user accounts")
public class AccountsController {
    private final AccountService accountService;
    private final AccountMapper accountMapper;

    @GetMapping(produces = "application/json")
    @Operation(summary = "Get all accounts")
    public ResponseEntity<List<AccountResponse>> getAllAccounts() {
        return ResponseEntity.ok(accountMapper.toResponseList(accountService.getAllAccounts()));
    }

    @GetMapping(path = "{id}", produces = "application/json")
    @Operation(summary = "Get account by ID")
    public ResponseEntity<AccountResponse> getOneAccount(@PathVariable String id) {
        Account account = accountService.getAccountById(id);
        if (account == null) throw new ResourceNotFoundException("Cannot provide an account with id=" + id);
        return ResponseEntity.ok(accountMapper.toResponse(account));
    }

    @DeleteMapping(path = "{id}")
    @Operation(summary = "Delete account by ID", description = "Requires admin role")
    public ResponseEntity<AccountResponse> deleteOneAccount(
            @PathVariable String id,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        if (jwtInfo == null || !jwtInfo.isAdmin()) {
            throw new com.sem3_5.elections.exceptions.UnAuthorizedException("Admin role is required to remove an account");
        }
        Account account = accountService.deleteAccountById(id);
        if (account == null) throw new ResourceNotFoundException("Cannot delete an account with id=" + id);
        return ResponseEntity.ok(accountMapper.toResponse(account));
    }
}
