package com.sem3_5.elections.api;

import com.sem3_5.elections.config.APIConfig;
import com.sem3_5.elections.dto.AccountResponse;
import com.sem3_5.elections.dto.LoginRequest;
import com.sem3_5.elections.dto.RegisterRequest;
import com.sem3_5.elections.exceptions.NotAcceptableException;
import com.sem3_5.elections.mapper.AccountMapper;
import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.security.JWToken;
import com.sem3_5.elections.service.IAccountService;
import org.springframework.security.crypto.password.PasswordEncoder;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/authentication")
public class AuthenticationController {

    private final APIConfig apiConfig;
    private final IAccountService accountService;
    private final AccountMapper accountMapper;
    private final PasswordEncoder passwordEncoder;

    @PostMapping(path = "/login")
    public ResponseEntity<AccountResponse> authenticateAccount(
                            @Valid @RequestBody LoginRequest loginRequest,
                            HttpServletRequest request) {

        String ipAddress = JWToken.getIpAddress(request);
        if (ipAddress == null) {
            throw new NotAcceptableException("Cannot identify your source IP-Address.");
        }

        Account account = accountService.findByEmail(loginRequest.getEmail());

        if (account == null || !passwordEncoder.matches(loginRequest.getPassword(), account.getHashedPassword())) {
            throw new NotAcceptableException("Cannot authenticate account with email=" + loginRequest.getEmail());
        }

        JWToken jwToken = new JWToken(account.getName(), account.getId(), account.getRole().name(), ipAddress);
        String tokenString = jwToken.encode(this.apiConfig.getIssuer(),
                this.apiConfig.getPassphrase(),
                this.apiConfig.getTokenDurationOfValidity());

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, createTokenCookie(tokenString).toString())
                .body(accountMapper.toResponse(account));
    }

    @PostMapping(path = "/register")
    public ResponseEntity<AccountResponse> registerAccount(
                            @Valid @RequestBody RegisterRequest registerRequest,
                            HttpServletRequest request) {

        String ipAddress = JWToken.getIpAddress(request);
        if (ipAddress == null) {
            throw new NotAcceptableException("Cannot identify your source IP-Address.");
        }

        Account account = accountService.registerAccount(
                registerRequest.getName(),
                registerRequest.getEmail(),
                registerRequest.getPassword());

        JWToken jwToken = new JWToken(account.getName(), account.getId(), account.getRole().name(), ipAddress);
        String tokenString = jwToken.encode(this.apiConfig.getIssuer(),
                this.apiConfig.getPassphrase(),
                this.apiConfig.getTokenDurationOfValidity());

        return ResponseEntity.status(201)
                .header(HttpHeaders.SET_COOKIE, createTokenCookie(tokenString).toString())
                .body(accountMapper.toResponse(account));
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
