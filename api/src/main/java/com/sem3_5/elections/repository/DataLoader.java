package com.sem3_5.elections.repository;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.model.Account.Role;

import java.util.List;

import static org.springframework.util.ClassUtils.getUserClass;

@Component
public class DataLoader implements CommandLineRunner {

    @Override
    @Transactional
    public void run(String... args)  {
        System.out.println("Running CommandLine Startup");
        this.createInitialAccounts();

        System.out.println("Injected accounts from " +
                (this.accountsRepo != null ? getUserClass(this.accountsRepo.getClass()).getName() : "none"));
    }

    @Autowired
    private EntityRepository<Account> accountsRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private void createInitialAccounts() {
        List<Account> accounts = this.accountsRepo.findAll();
        if (accounts.size() > 0) return;
        System.out.println("Configuring some initial accounts in the repository");

        String encodedPassword = passwordEncoder.encode("welcome");

        Account admin = new Account("admin@hva.nl", "Admin");
        admin.setHashedPassword(encodedPassword);
        admin.setRole(Role.ADMIN);
        accounts.add(this.accountsRepo.save(admin));

        for (String[] userData : new String[][]{
                {"user1@hva.nl", "User1"},
                {"user2@hva.nl", "User2"},
                {"user3@hva.nl", "User3"}
        }) {
            Account account = new Account(userData[0], userData[1]);
            account.setHashedPassword(encodedPassword);
            accounts.add(this.accountsRepo.save(account));
        }

        for (Account a : accounts) {
            System.out.println("Added account: " + a + " (initial password = 'welcome')");
        }
    }
}
