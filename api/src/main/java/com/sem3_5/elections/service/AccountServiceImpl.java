package com.sem3_5.elections.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sem3_5.elections.dto.BookmarkToggleResponse;
import com.sem3_5.elections.dto.MyBookmarksResponse;
import com.sem3_5.elections.dto.NewsBookmarkRequest;
import com.sem3_5.elections.dto.UpdateNotificationPrefsRequest;
import com.sem3_5.elections.exceptions.NotAcceptableException;
import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.model.SavedNews;
import com.sem3_5.elections.repository.AccountRepository;

import lombok.RequiredArgsConstructor;

/**
 * Implementation of {@link AccountService} providing account business logic.
 */
/**
 * Implementation of {@link AccountService} providing Account business logic.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class AccountServiceImpl implements AccountService {
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Account getAccountById(String accountId) {
        return accountRepository.findById(accountId);
    }

    @Override
    public Account deleteAccountById(String accountId) {
        return accountRepository.deleteById(accountId);
    }

    @Override
    @Transactional(readOnly = true)
    public Account findByEmail(String email) {
        return accountRepository.findByEmail(email);
    }

    @Override
    public Account registerAccount(String name, String email, String password) {
        if (accountRepository.findByEmail(email) != null) {
            throw new NotAcceptableException("An account with email=" + email + " already exists.");
        }
        Account account = new Account(email, name);
        account.setHashedPassword(passwordEncoder.encode(password));
        return accountRepository.save(account);
    }

    @Override
    public Account updateAccount(String accountId, String name, String email) {
        Account account = accountRepository.findById(accountId);
        if (account == null) throw new NotAcceptableException("Account not found.");
        Account existing = accountRepository.findByEmail(email);
        if (existing != null && !existing.getId().toString().equals(accountId)) {
            throw new NotAcceptableException("An account with email=" + email + " already exists.");
        }
        account.setName(name);
        account.setEmail(email);
        return accountRepository.save(account);
    }

    @Override
    public Account updateAvatarUrl(String accountId, String avatarUrl) {
        Account account = accountRepository.findById(accountId);
        if (account == null) throw new NotAcceptableException("Account not found.");
        account.setAvatarUrl(avatarUrl != null && !avatarUrl.isBlank() ? avatarUrl.trim() : null);
        return accountRepository.save(account);
    }

    @Override
    public Account updateProfileColor(String accountId, String profileColor) {
        Account account = accountRepository.findById(accountId);
        if (account == null) throw new NotAcceptableException("Account not found.");
        account.setProfileColor(profileColor);
        return accountRepository.save(account);
    }

    @Override
    public Account updateNotificationPrefs(String accountId, UpdateNotificationPrefsRequest request) {
        Account account = accountRepository.findById(accountId);
        if (account == null) throw new NotAcceptableException("Account not found.");
        account.setEmailReplies(request.isEmailReplies());
        account.setEmailLikes(request.isEmailLikes());
        account.setEmailNews(request.isEmailNews());
        account.setEmailFollowed(request.isEmailFollowed());
        return accountRepository.save(account);
    }

    @Override
    public Account changePassword(String accountId, String currentPassword, String newPassword) {
        Account account = accountRepository.findById(accountId);
        if (account == null) throw new NotAcceptableException("Account not found.");
        if (!passwordEncoder.matches(currentPassword, account.getHashedPassword())) {
            throw new NotAcceptableException("Huidig wachtwoord is onjuist.");
        }
        account.setHashedPassword(passwordEncoder.encode(newPassword));
        return accountRepository.save(account);
    }

    @Override
    @Transactional(readOnly = true)
    public MyBookmarksResponse getMyBookmarks(String accountId) {
        Account account = accountRepository.findById(accountId);
        if (account == null) throw new NotAcceptableException("Account not found.");
        return new MyBookmarksResponse(account.getBookmarkedForumIds(), account.getBookmarkedNews());
    }

    @Override
    public BookmarkToggleResponse toggleForumBookmark(String accountId, Long forumId) {
        Account account = accountRepository.findById(accountId);
        if (account == null) throw new NotAcceptableException("Account not found.");
        boolean wasBookmarked = account.getBookmarkedForumIds().contains(forumId);
        if (wasBookmarked) {
            account.getBookmarkedForumIds().remove(forumId);
        } else {
            account.getBookmarkedForumIds().add(forumId);
        }
        accountRepository.save(account);
        return new BookmarkToggleResponse(!wasBookmarked);
    }

    @Override
    public BookmarkToggleResponse toggleNewsBookmark(String accountId, NewsBookmarkRequest request) {
        Account account = accountRepository.findById(accountId);
        if (account == null) throw new NotAcceptableException("Account not found.");
        boolean wasBookmarked = account.getBookmarkedNews().stream()
                .anyMatch(n -> n.getUrl().equals(request.getUrl()));
        if (wasBookmarked) {
            account.getBookmarkedNews().removeIf(n -> n.getUrl().equals(request.getUrl()));
        } else {
            account.getBookmarkedNews().add(new SavedNews(
                    request.getUrl(),
                    request.getTitle(),
                    request.getImageUrl(),
                    request.getSource(),
                    request.getPublishedAt()
            ));
        }
        accountRepository.save(account);
        return new BookmarkToggleResponse(!wasBookmarked);
    }
}
