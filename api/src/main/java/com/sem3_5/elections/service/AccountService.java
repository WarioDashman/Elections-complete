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

    /**
     * Returns all accounts in the system.
     *
     * @return list of all accounts
     */
    List<Account> getAllAccounts();

    /**
     * Returns the account with the given ID, or {@code null} if not found.
     *
     * @param accountId the account's UUID as a string
     * @return matching account, or {@code null}
     */
    Account getAccountById(String accountId);

    /**
     * Deletes the account with the given ID and returns it.
     *
     * @param accountId the account's UUID as a string
     * @return the deleted account
     */
    Account deleteAccountById(String accountId);

    /**
     * Returns the account with the given email address, or {@code null} if not found.
     *
     * @param email the email address to look up
     * @return matching account, or {@code null}
     */
    Account findByEmail(String email);

    /**
     * Creates and persists a new account with the given details.
     *
     * @param name     the display name
     * @param email    the email address
     * @param password the raw password (will be hashed)
     * @return the newly created account
     */
    Account registerAccount(String name, String email, String password);

    /**
     * Updates the name and email of the given account.
     *
     * @param accountId the account's UUID as a string
     * @param name      the new display name
     * @param email     the new email address
     * @return the updated account
     */
    Account updateAccount(String accountId, String name, String email);

    /**
     * Updates the profile colour of the given account.
     *
     * @param accountId    the account's UUID as a string
     * @param profileColor the new hex colour string
     * @return the updated account
     */
    Account updateProfileColor(String accountId, String profileColor);

    /**
     * Updates the avatar URL of the given account.
     *
     * @param accountId the account's UUID as a string
     * @param avatarUrl the new avatar URL
     * @return the updated account
     */
    Account updateAvatarUrl(String accountId, String avatarUrl);

    /**
     * Updates the email notification preferences of the given account.
     *
     * @param accountId the account's UUID as a string
     * @param request   the notification preferences to apply
     * @return the updated account
     */
    Account updateNotificationPrefs(String accountId, UpdateNotificationPrefsRequest request);

    /**
     * Changes the password of the given account after verifying the current password.
     *
     * @param accountId       the account's UUID as a string
     * @param currentPassword the current raw password for verification
     * @param newPassword     the new raw password (will be hashed)
     * @return the updated account
     */
    Account changePassword(String accountId, String currentPassword, String newPassword);

    /**
     * Returns the bookmarked forum IDs and saved news articles for the given account.
     *
     * @param accountId the account's UUID as a string
     * @return the account's bookmarks
     */
    MyBookmarksResponse getMyBookmarks(String accountId);

    /**
     * Toggles a forum bookmark for the given account.
     * Adds the bookmark if not present, removes it if already bookmarked.
     *
     * @param accountId the account's UUID as a string
     * @param forumId   the forum's database ID
     * @return response indicating the new bookmark state
     */
    BookmarkToggleResponse toggleForumBookmark(String accountId, Long forumId);

    /**
     * Toggles a news article bookmark for the given account.
     * Adds the bookmark if not present, removes it if already bookmarked.
     *
     * @param accountId the account's UUID as a string
     * @param request   the request containing the news article URL or ID
     * @return response indicating the new bookmark state
     */
    BookmarkToggleResponse toggleNewsBookmark(String accountId, NewsBookmarkRequest request);
}
