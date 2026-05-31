package com.sem3_5.elections.service;

import com.sem3_5.elections.config.APIConfig;
import com.sem3_5.elections.exceptions.NotAcceptableException;
import com.sem3_5.elections.exceptions.UnAuthorizedException;
import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.model.RefreshToken;
import com.sem3_5.elections.repository.AccountRepository;
import com.sem3_5.elections.security.JWToken;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Implementation of {@link AuthenticationService} providing authentication business logic.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class AuthenticationServiceImpl implements AuthenticationService {

    private final AccountService accountService;
    private final AccountRepository accountRepository;
    private final APIConfig apiConfig;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Account login(String email, String password) {
        Account account = accountService.findByEmail(email);

        if (account == null || !passwordEncoder.matches(password, account.getHashedPassword())) {
            throw new NotAcceptableException("Cannot authenticate account with email=" + email);
        }

        return account;
    }

    @Override
    public Account register(String name, String email, String password) {
        return accountService.registerAccount(name, email, password);
    }

    @Override
    public String generateToken(Account account, String ipAddress) {
        JWToken jwToken = new JWToken(account.getName(), account.getId(), account.getRole().name(), ipAddress);
        return jwToken.encode(apiConfig.getIssuer(), apiConfig.getPassphrase(), apiConfig.getTokenDurationOfValidity());
    }

    @Override
    public RefreshToken createRefreshToken(Account account) {
        RefreshToken token = new RefreshToken(UUID.randomUUID().toString(), account);
        return accountRepository.saveRefreshToken(token);
    }

    @Override
    public RefreshToken validateAndRotateRefreshToken(String token) {
        RefreshToken refreshToken = accountRepository.findRefreshToken(token);
        if (refreshToken == null) {
            throw new UnAuthorizedException("Invalid refresh token.");
        }
        if (refreshToken.isExpired()) {
            accountRepository.deleteRefreshToken(token);
            throw new UnAuthorizedException("Refresh token has expired. Please log in again.");
        }
        accountRepository.deleteRefreshToken(token);
        return createRefreshToken(refreshToken.getAccount());
    }

    @Override
    public void revokeRefreshTokens(Account account) {
        accountRepository.deleteRefreshTokensByAccount(account);
    }
}
