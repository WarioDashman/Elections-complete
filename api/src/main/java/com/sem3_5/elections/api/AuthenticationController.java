package com.sem3_5.elections.api;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.sem3_5.elections.config.APIConfig;
import com.sem3_5.elections.exceptions.NotAcceptableException;
import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.security.JWToken;
import com.sem3_5.elections.service.IAccountService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequiredArgsConstructor
@RequestMapping("/authentication")
public class AuthenticationController {

    private final APIConfig apiConfig;
    private final IAccountService accountService;

    @PostMapping(path = "/login")
    public ResponseEntity<Account> authenticateAccount(
                            @RequestBody ObjectNode signInInfo,
                            HttpServletRequest request) {

        if (!signInInfo.has("email") || !signInInfo.has("password")) {
            throw new NotAcceptableException("Email and password are required.");
        }

        String email = signInInfo.get("email").asText();
        String password = signInInfo.get("password").asText();

        String ipAddress = JWToken.getIpAddress(request);
        if (ipAddress == null) {
            throw new NotAcceptableException("Cannot identify your source IP-Address.");
        }

        Account account = accountService.findByEmail(email);

        if (account == null || !account.verifyPassword(password)) {
            throw new NotAcceptableException("Cannot authenticate account with email=" + email);
        }

        JWToken jwToken = new JWToken(account.getName(), account.getId(), account.getRole(), ipAddress);
        String tokenString = jwToken.encode(this.apiConfig.getIssuer(),
                this.apiConfig.getPassphrase(),
                this.apiConfig.getTokenDurationOfValidity());

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, createTokenCookie(tokenString).toString())
                .body(account);
    }

    @PostMapping(path = "/register")
    public ResponseEntity<Account> registerAccount(
                            @RequestBody ObjectNode registerInfo,
                            HttpServletRequest request) {

        if (!registerInfo.has("name") || !registerInfo.has("email") || !registerInfo.has("password")) {
            throw new NotAcceptableException("Name, email and password are required.");
        }

        String name = registerInfo.get("name").asText();
        String email = registerInfo.get("email").asText();
        String password = registerInfo.get("password").asText();

        String ipAddress = JWToken.getIpAddress(request);
        if (ipAddress == null) {
            throw new NotAcceptableException("Cannot identify your source IP-Address.");
        }

        Account account = accountService.registerAccount(name, email, password);

        JWToken jwToken = new JWToken(account.getName(), account.getId(), account.getRole(), ipAddress);
        String tokenString = jwToken.encode(this.apiConfig.getIssuer(),
                this.apiConfig.getPassphrase(),
                this.apiConfig.getTokenDurationOfValidity());

        return ResponseEntity.status(201)
                .header(HttpHeaders.SET_COOKIE, createTokenCookie(tokenString).toString())
                .body(account);
    }

    @PostMapping(path = "/logout")
    public ResponseEntity<Void> logout() {
        ResponseCookie expiredCookie = ResponseCookie.from("jwt_token", "")
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(0)
                .sameSite("Lax")
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, expiredCookie.toString())
                .build();
    }

    private ResponseCookie createTokenCookie(String token) {
        return ResponseCookie.from("jwt_token", token)
                .httpOnly(true)
                .secure(false) // set to true in production (requires HTTPS)
                .path("/")
                .maxAge(this.apiConfig.getTokenDurationOfValidity())
                .sameSite("Lax")
                .build();
    }
}
