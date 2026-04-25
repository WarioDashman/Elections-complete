package com.sem3_5.elections.api;

import com.sem3_5.elections.exceptions.*;
import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.security.JWToken;
import com.sem3_5.elections.service.IAccountService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/accounts")
public class AccountsController {
    private final IAccountService accountService;

    @GetMapping(path = "", produces = "application/json")
    public ResponseEntity<List<Account>> getAllAccounts() {
        return ResponseEntity.ok(accountService.getAllAccounts());
    }

    @GetMapping(path = "{id}", produces = "application/json")
    public ResponseEntity<Account> getOneAccount(@PathVariable() String id) {
        Account account = accountService.getAccountById(id);

        if (account == null) {
            throw new ResourceNotFoundException("Cannot provide an account with id="+id);
        }

        return ResponseEntity.ok().body(account);
    }

    @DeleteMapping(path = "{id}")
    public ResponseEntity<Account> deleteOneAccount(@PathVariable() String id,
       @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {

        if (jwtInfo == null || !jwtInfo.isAdmin()) {
            throw new UnAuthorizedException(
                    "Admin role is required to remove an account");
        }
        Account account = accountService.deleteAccountById(id);

        if (account == null) {
            throw new ResourceNotFoundException("Cannot delete an account with id="+id);
        }

        return ResponseEntity.ok().body(account);
    }
}
