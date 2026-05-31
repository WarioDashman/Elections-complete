package com.sem3_5.elections.service;

import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.model.RefreshToken;

/**
 * Service interface defining authentication business operations.
 */
public interface AuthenticationService {

    /**
     * Authenticates a user by email and password.
     *
     * @param email    the user's email address
     * @param password the raw password to verify
     * @return the authenticated account
     */
    Account login(String email, String password);

    /**
     * Registers a new account with the given credentials.
     *
     * @param name     the display name
     * @param email    the email address
     * @param password the raw password (will be hashed)
     * @return the newly created account
     */
    Account register(String name, String email, String password);

    /**
     * Generates a signed JWT token for the given account and client IP address.
     *
     * @param account   the authenticated account
     * @param ipAddress the client's IP address, embedded in the token
     * @return the signed JWT token string
     */
    String generateToken(Account account, String ipAddress);

    /**
     * Creates and persists a new refresh token for the given account.
     *
     * @param account the account to create the refresh token for
     * @return the newly created refresh token
     */
    RefreshToken createRefreshToken(Account account);

    /**
     * Validates the given refresh token, rotates it (invalidates old, creates new), and returns the new token.
     *
     * @param token the raw refresh token string
     * @return the new refresh token after rotation
     */
    RefreshToken validateAndRotateRefreshToken(String token);

    /**
     * Revokes all refresh tokens belonging to the given account.
     *
     * @param account the account whose refresh tokens should be revoked
     */
    void revokeRefreshTokens(Account account);
}
