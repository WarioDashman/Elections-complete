package com.sem3_5.elections.service;

import java.util.List;

import com.sem3_5.elections.dto.BookmarkToggleResponse;
import com.sem3_5.elections.dto.MyBookmarksResponse;
import com.sem3_5.elections.dto.NewsBookmarkRequest;
import com.sem3_5.elections.dto.UpdateNotificationPrefsRequest;
import com.sem3_5.elections.model.Account;

/**
 * Service interface defining account business operations.
 */
public interface AccountService {

    List<Account> getAllAccounts();

    Account getAccountById(String accountId);

    Account deleteAccountById(String accountId);

    Account findByEmail(String email);

    Account registerAccount(String name, String email, String password);

    Account updateAccount(String accountId, String name, String email);

    Account updateProfileColor(String accountId, String profileColor);

    Account updateAvatarUrl(String accountId, String avatarUrl);

    Account updateNotificationPrefs(String accountId, UpdateNotificationPrefsRequest request);

    Account changePassword(String accountId, String currentPassword, String newPassword);

    MyBookmarksResponse getMyBookmarks(String accountId);

    BookmarkToggleResponse toggleForumBookmark(String accountId, Long forumId);

    BookmarkToggleResponse toggleNewsBookmark(String accountId, NewsBookmarkRequest request);
}
