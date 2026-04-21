package com.sem3_5.elections.api;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.sem3_5.elections.config.APIConfig;
import com.sem3_5.elections.exceptions.*;
import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.repository.AccountRepository;
import com.sem3_5.elections.security.JWToken;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/authentication")
public class AuthenticationController {

    private final APIConfig apiConfig;
    private final AccountRepository accountsRepo;

    @PostMapping(path = "/login")
    public ResponseEntity<Account> authenticateAccount(
                            @RequestBody ObjectNode signInInfo,
                            HttpServletRequest request) {

        String email = signInInfo.get("email").asText();
        String password = signInInfo.get("password").asText();

        // check whether we need and have the source IP-address of the user
        String ipAddress = JWToken.getIpAddress(request);
        if (ipAddress == null) {
            throw new NotAcceptableException("Cannot identify your source IP-Address.");
        }

        List<Account> accounts = accountsRepo.findByQuery("Accounts_find_by_email", email);
        Account account = accounts.size() > 0 ? accounts.get(0) : null;
        System.out.println(accounts);

        if (account == null || !account.verfiyPassword(password)) {
            throw new NotAcceptableException("Cannot authenticate account with email=" + email);
        }

        // Issue a token for the account, valid for some time
        JWToken jwToken = new JWToken(account.getName(), account.getId(), account.getRole(), ipAddress);
        String tokenString = jwToken.encode(this.apiConfig.getIssuer(),
                this.apiConfig.getPassphrase(),
                this.apiConfig.getTokenDurationOfValidity());

        return ResponseEntity.accepted()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenString)
                .body(account);
    }

    @PostMapping(path = "/register")
    public ResponseEntity<Account> registerAccount(
                            @RequestBody ObjectNode registerInfo,
                            HttpServletRequest request) {

        String name = registerInfo.get("name").asText();
        String email = registerInfo.get("email").asText();
        String password = registerInfo.get("password").asText();

        // check whether we need and have the source IP-address of the user
        String ipAddress = JWToken.getIpAddress(request);
        if (ipAddress == null) {
            throw new NotAcceptableException("Cannot identify your source IP-Address.");
        }

        // block registration if the email is already in use
        List<Account> existing = accountsRepo.findByQuery("Accounts_find_by_email", email);
        if (!existing.isEmpty()) {
            throw new NotAcceptableException("An account with email=" + email + " already exists.");
        }

        // create and persist the new account
        Account account = new Account(0, email, name);
        account = accountsRepo.save(account);
        account.setPassword(password);
        account = accountsRepo.save(account);

        // issue a token so the user is logged in immediately after registering
        JWToken jwToken = new JWToken(account.getName(), account.getId(), account.getRole(), ipAddress);
        String tokenString = jwToken.encode(this.apiConfig.getIssuer(),
                this.apiConfig.getPassphrase(),
                this.apiConfig.getTokenDurationOfValidity());

        return ResponseEntity.status(201)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenString)
                .body(account);
    }
}
