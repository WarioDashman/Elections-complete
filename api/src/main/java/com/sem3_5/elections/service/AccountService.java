package com.sem3_5.elections.service;

import java.util.List;

import org.springframework.stereotype.Service;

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
        List<Account> accounts = accountRepository.findAll();
        return accounts;
    }

    @Override
    public Account getAccountById(String accountId) {
        Account account = accountRepository.findById(accountId);
        return account;
    }

    @Override
    public Account deleteAccountById(String accountId) {
        Account account = accountRepository.deleteById(accountId);
        return account;
    }
}
