package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.model.RefreshToken;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Repository for Account persistence, providing JPQL query methods.
 */
@Repository
@Transactional
public class AccountRepository extends EntityRepository<Account> {

    protected AccountRepository() {
        super(Account.class);
    }

    @Override
    public Account findById(String id) {
        try {
            return entityManager.find(Account.class, UUID.fromString(id));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Returns the account with the given email address, or {@code null} if none exists.
     *
     * @param email the email address to look up
     * @return matching account, or {@code null}
     */
    public Account findByEmail(String email) {
        return entityManager.createQuery(
                "SELECT a FROM Account a WHERE a.email = :email", Account.class)
                .setParameter("email", email)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    /**
     * Persists or merges the given refresh token.
     *
     * @param token the refresh token to save
     * @return the managed refresh token instance
     */
    public RefreshToken saveRefreshToken(RefreshToken token) {
        return entityManager.merge(token);
    }

    /**
     * Returns the refresh token matching the given token string, or {@code null} if not found.
     *
     * @param token the raw token string
     * @return matching refresh token, or {@code null}
     */
    public RefreshToken findRefreshToken(String token) {
        return entityManager.createQuery(
                "SELECT rt FROM RefreshToken rt WHERE rt.token = :token", RefreshToken.class)
                .setParameter("token", token)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    /**
     * Deletes the refresh token matching the given token string.
     *
     * @param token the raw token string to delete
     */
    public void deleteRefreshToken(String token) {
        entityManager.createQuery(
                "DELETE FROM RefreshToken rt WHERE rt.token = :token")
                .setParameter("token", token)
                .executeUpdate();
    }

    /**
     * Deletes all refresh tokens belonging to the given account.
     *
     * @param account the account whose refresh tokens should be revoked
     */
    public void deleteRefreshTokensByAccount(Account account) {
        entityManager.createQuery(
                "DELETE FROM RefreshToken rt WHERE rt.account = :account")
                .setParameter("account", account)
                .executeUpdate();
    }
}
