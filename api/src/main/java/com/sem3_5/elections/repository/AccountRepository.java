package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.Account;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class AccountRepository extends EntityRepository<Account> {

    protected AccountRepository() {
        super(Account.class);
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
