package com.sem3_5.elections.service;

import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.model.RefreshToken;

/**
 * Service interface defining authentication business operations.
 */
public interface AuthenticationService {
    Account login(String email, String password);
    Account register(String name, String email, String password);
    String generateToken(Account account, String ipAddress);
    RefreshToken createRefreshToken(Account account);
    RefreshToken validateAndRotateRefreshToken(String token);
    void revokeRefreshTokens(Account account);
}
