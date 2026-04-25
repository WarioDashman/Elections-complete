package com.sem3_5.elections.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sem3_5.elections.exceptions.NotAcceptableException;
import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.repository.AccountRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class AccountService implements IAccountService {
    private final AccountRepository accountRepository;

    @Override
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    @Override
    public Account getAccountById(String accountId) {
        return accountRepository.findById(accountId);
    }

    @Override
    public Account deleteAccountById(String accountId) {
        return accountRepository.deleteById(accountId);
    }

    @Override
    public Account findByEmail(String email) {
        List<Account> accounts = accountRepository.findByQuery("Accounts_find_by_email", email);
        return accounts.isEmpty() ? null : accounts.get(0);
    }

    @Override
    public Account registerAccount(String name, String email, String password) {
        List<Account> existing = accountRepository.findByQuery("Accounts_find_by_email", email);
        if (!existing.isEmpty()) {
            throw new NotAcceptableException("An account with email=" + email + " already exists.");
        }
        Account account = new Account(0, email, name);
        account = accountRepository.save(account);
        account.setPassword(password);
        return accountRepository.save(account);
    }
}
