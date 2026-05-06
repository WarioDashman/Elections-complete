package com.sem3_5.elections.service;

import java.util.List;

import com.sem3_5.elections.model.Account;

public interface IAccountService {

    List<Account> getAllAccounts();

    Account getAccountById(String accountId);

    Account deleteAccountById(String accountId);

    Account findByEmail(String email);

    Account registerAccount(String name, String email, String password);
}
