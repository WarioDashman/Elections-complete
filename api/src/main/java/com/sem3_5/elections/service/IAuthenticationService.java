package com.sem3_5.elections.service;

import com.sem3_5.elections.model.Account;

public interface IAuthenticationService {
    Account login(String email, String password);
    Account register(String name, String email, String password);
    String generateToken(Account account, String ipAddress);
}
