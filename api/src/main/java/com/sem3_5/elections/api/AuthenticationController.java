package com.sem3_5.elections.api;

import com.sem3_5.elections.config.APIConfig;
import com.sem3_5.elections.dto.AccountResponse;
import com.sem3_5.elections.dto.LoginRequest;
import com.sem3_5.elections.dto.RegisterRequest;
import com.sem3_5.elections.exceptions.NotAcceptableException;
import com.sem3_5.elections.mapper.AccountMapper;
import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.security.JWToken;
import com.sem3_5.elections.service.AccountService;
import com.sem3_5.elections.service.AuthenticationService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing authentication endpoints.
 * 
 * @author Ali Bahadur
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/authentication")
@Tag(name = "Authentication", description = "Endpoints for login, registration and logout")
public class AuthenticationController {

    private final AuthenticationService authenticationService;
    private final AccountService accountService;
    private final AccountMapper accountMapper;
    private final APIConfig apiConfig;

    @GetMapping(path = "/me")
    @Operation(summary = "Return the currently authenticated account")
    public ResponseEntity<AccountResponse> getCurrentAccount(
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        Account account = accountService.getAccountById(jwtInfo.getAccountId().toString());
        if (account == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(accountMapper.toResponse(account));
    }

    @PostMapping(path = "/login")
    @Operation(summary = "Log in to an existing account")
    public ResponseEntity<AccountResponse> authenticateAccount(
                            @Valid @RequestBody LoginRequest loginRequest,
                            HttpServletRequest request) {

        String ipAddress = JWToken.getIpAddress(request);
        if (ipAddress == null) {
            throw new NotAcceptableException("Cannot identify your source IP-Address.");
        }

        Account account = authenticationService.login(loginRequest.getEmail(), loginRequest.getPassword());
        String tokenString = authenticationService.generateToken(account, ipAddress);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, createTokenCookie(tokenString).toString())
                .body(accountMapper.toResponse(account));
    }

    @PostMapping(path = "/register")
    @Operation(summary = "Register a new account")
    public ResponseEntity<AccountResponse> registerAccount(
                            @Valid @RequestBody RegisterRequest registerRequest,
                            HttpServletRequest request) {

        String ipAddress = JWToken.getIpAddress(request);
        if (ipAddress == null) {
            throw new NotAcceptableException("Cannot identify your source IP-Address.");
        }

        Account account = authenticationService.register(
                registerRequest.getName(),
                registerRequest.getEmail(),
                registerRequest.getPassword());
        String tokenString = authenticationService.generateToken(account, ipAddress);

        return ResponseEntity.status(201)
                .header(HttpHeaders.SET_COOKIE, createTokenCookie(tokenString).toString())
                .body(accountMapper.toResponse(account));
    }

    @PostMapping(path = "/logout")
    @Operation(summary = "Log out and clear the session cookie")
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
