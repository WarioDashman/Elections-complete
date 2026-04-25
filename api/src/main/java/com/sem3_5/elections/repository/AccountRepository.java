package com.sem3_5.elections.repository;

import org.springframework.stereotype.Repository;

import com.sem3_5.elections.model.Account;

import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public class AccountRepository extends EntityRepository<Account> {

    protected AccountRepository() {
        super(Account.class);
    }

    public List<Account> findByQuery(String jpqlName, Object ...params) {
        TypedQuery<Account> query =
                this.entityManager.createNamedQuery(jpqlName, Account.class);

        // TODO resolve all parameter values into the query
        for (int i = 0; i < params.length; i++) {
            query.setParameter(i+1, params[i]);
        }
        // execute the query and return the result
        return query.getResultList();
    }
}
