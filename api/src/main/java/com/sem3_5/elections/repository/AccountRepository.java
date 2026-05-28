package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.model.RefreshToken;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Repository for Account persistence, providing JPQL query methods.
 */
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

    public Account findByEmail(String email) {
        return entityManager.createQuery(
                "SELECT a FROM Account a WHERE a.email = :email", Account.class)
                .setParameter("email", email)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public RefreshToken saveRefreshToken(RefreshToken token) {
        return entityManager.merge(token);
    }

    public RefreshToken findRefreshToken(String token) {
        return entityManager.createQuery(
                "SELECT rt FROM RefreshToken rt WHERE rt.token = :token", RefreshToken.class)
                .setParameter("token", token)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public void deleteRefreshToken(String token) {
        entityManager.createQuery(
                "DELETE FROM RefreshToken rt WHERE rt.token = :token")
                .setParameter("token", token)
                .executeUpdate();
    }

    public void deleteRefreshTokensByAccount(Account account) {
        entityManager.createQuery(
                "DELETE FROM RefreshToken rt WHERE rt.account = :account")
                .setParameter("account", account)
                .executeUpdate();
    }
}
