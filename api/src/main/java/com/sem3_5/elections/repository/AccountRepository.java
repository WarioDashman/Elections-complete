package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.Account;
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
}
