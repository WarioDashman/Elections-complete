package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.AccountResponse;
import com.sem3_5.elections.exceptions.ResourceNotFoundException;
import com.sem3_5.elections.exceptions.UnAuthorizedException;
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
 * REST controller exposing admin endpoints for managing user accounts.
 *
 * <p>Endpoints in this controller require the user to have an admin role, which is verified by checking the JWT token information.</p>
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

    /**
     * Returns all accounts in the system. Requires admin role.
     * 
     * @return list of accounts
     */
    @GetMapping(produces = "application/json")
    @Operation(summary = "Get all accounts")
    public ResponseEntity<List<AccountResponse>> getAllAccounts(
        @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        if (jwtInfo == null || !jwtInfo.isAdmin()) {
            throw new UnAuthorizedException("Admin role is required to view all accounts");
        }
        return ResponseEntity.ok(accountMapper.toResponseList(accountService.getAllAccounts()));
    }

    /**
     * Returns a single account by ID. Requires admin role.
     *
     * @param id the account ID
     * @return the account
     */
    @GetMapping(path = "{id}", produces = "application/json")
    @Operation(summary = "Get account by ID")
    public ResponseEntity<AccountResponse> getOneAccount(
            @PathVariable String id,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        if (jwtInfo == null || !jwtInfo.isAdmin()) {
            throw new UnAuthorizedException("Admin role is required to view an account");
        }
        Account account = accountService.getAccountById(id);
        if (account == null) throw new ResourceNotFoundException("Cannot provide an account with id=" + id);
        return ResponseEntity.ok(accountMapper.toResponse(account));
    }

    /**
     * Deletes an account by ID. Requires admin role.
     *
     * @param id the account ID
     * @return the deleted account
     */
    @DeleteMapping(path = "{id}")
    @Operation(summary = "Delete account by ID", description = "Requires admin role")
    public ResponseEntity<AccountResponse> deleteOneAccount(
            @PathVariable String id,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        if (jwtInfo == null || !jwtInfo.isAdmin()) {
            throw new UnAuthorizedException("Admin role is required to remove an account");
        }
        Account account = accountService.deleteAccountById(id);
        if (account == null) throw new ResourceNotFoundException("Cannot delete an account with id=" + id);
        return ResponseEntity.ok(accountMapper.toResponse(account));
    }
}
