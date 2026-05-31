package com.sem3_5.elections.api;

import com.sem3_5.elections.config.APIConfig;
import com.sem3_5.elections.dto.AccountResponse;
import com.sem3_5.elections.dto.LoginRequest;
import com.sem3_5.elections.dto.RegisterRequest;
import com.sem3_5.elections.exceptions.NotAcceptableException;
import com.sem3_5.elections.mapper.AccountMapper;
import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.model.RefreshToken;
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
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing endpoints for authentication, registration, token refresh and logout.
 *
 * <p>Endpoints in this controller do not require authentication, except for the /me endpoint which returns the current account based on the JWT token.</p>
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

    /**
     * Returns the currently authenticated account based on the JWT token.
     *
     * @param jwtInfo the JWT token information extracted from the request
     * @return the current account or 404 if not found
     */
    @GetMapping(path = "/me")
    @Operation(summary = "Return the currently authenticated account")
    public ResponseEntity<AccountResponse> getCurrentAccount(
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        Account account = accountService.getAccountById(jwtInfo.getAccountId().toString());
        if (account == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(accountMapper.toResponse(account));
    }

    /**
     * Logs in to an existing account.
     *
     * @param loginRequest the login request containing email and password
     * @param request      the HTTP request
     * @return the authenticated account or 401 if authentication fails
     */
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
        RefreshToken refreshToken = authenticationService.createRefreshToken(account);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, createJwtCookie(tokenString).toString())
                .header(HttpHeaders.SET_COOKIE, createRefreshCookie(refreshToken.getToken()).toString())
                .body(accountMapper.toResponse(account));
    }

    /**
     * Registers a new account.
     *
     * @param registerRequest the registration request containing name, email and password
     * @param request         the HTTP request
     * @return the newly created account or 400 if registration fails
     */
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
        RefreshToken refreshToken = authenticationService.createRefreshToken(account);

        return ResponseEntity.status(201)
                .header(HttpHeaders.SET_COOKIE, createJwtCookie(tokenString).toString())
                .header(HttpHeaders.SET_COOKIE, createRefreshCookie(refreshToken.getToken()).toString())
                .body(accountMapper.toResponse(account));
    }

    /**
     * Uses a refresh token to obtain a new JWT access token.
     *
     * @param refreshTokenValue the refresh token
     * @param request           the HTTP request
     * @return the updated tokens or 400 if the refresh token is invalid
     */
    @PostMapping(path = "/refresh")
    @Operation(summary = "Use a refresh token to obtain a new JWT access token")
    public ResponseEntity<Void> refreshAccessToken(
            @CookieValue(name = "refresh_token", required = false) String refreshTokenValue,
            HttpServletRequest request) {

        if (refreshTokenValue == null) {
            throw new NotAcceptableException("No refresh token provided.");
        }

        String ipAddress = JWToken.getIpAddress(request);
        if (ipAddress == null) {
            throw new NotAcceptableException("Cannot identify your source IP-Address.");
        }

        RefreshToken rotated = authenticationService.validateAndRotateRefreshToken(refreshTokenValue);
        String newJwt = authenticationService.generateToken(rotated.getAccount(), ipAddress);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, createJwtCookie(newJwt).toString())
                .header(HttpHeaders.SET_COOKIE, createRefreshCookie(rotated.getToken()).toString())
                .build();
    }

    /**
     * Logs out and clears all session cookies. If the user is authenticated, also revokes all refresh tokens from the database.
     *
     * @param refreshTokenValue the refresh token (optional)
     * @param jwtInfo           the JWT token information extracted from the request (optional)
     * @return 200 OK with cleared cookies
     */
    @PostMapping(path = "/logout")
    @Operation(summary = "Log out and clear all session cookies")
    public ResponseEntity<Void> logout(
            @CookieValue(name = "refresh_token", required = false) String refreshTokenValue,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME, required = false) JWToken jwtInfo) {

        // Revoke refresh tokens from DB if user is authenticated
        if (jwtInfo != null) {
            Account account = accountService.getAccountById(jwtInfo.getAccountId().toString());
            if (account != null) {
                authenticationService.revokeRefreshTokens(account);
            }
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, expiredCookie("jwt_token").toString())
                .header(HttpHeaders.SET_COOKIE, expiredCookie("refresh_token").toString())
                .build();
    }

    // Helper methods to create and expire cookies

    private ResponseCookie createJwtCookie(String token) {
        return ResponseCookie.from("jwt_token", token)
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(this.apiConfig.getTokenDurationOfValidity())
                .sameSite("Lax")
                .build();
    }

    private ResponseCookie createRefreshCookie(String token) {
        return ResponseCookie.from("refresh_token", token)
                .httpOnly(true)
                .secure(false)
                .path("/authentication/refresh")
                .maxAge(RefreshToken.REFRESH_TOKEN_DURATION_DAYS * 24L * 60 * 60)
                .sameSite("Lax")
                .build();
    }

    private ResponseCookie expiredCookie(String name) {
        return ResponseCookie.from(name, "")
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(0)
                .sameSite("Lax")
                .build();
    }
}
