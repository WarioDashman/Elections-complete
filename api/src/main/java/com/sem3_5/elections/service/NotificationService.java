package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.NotificationDto;

import java.util.List;
import java.util.UUID;

/**
 * Service interface defining notification business operations.
 */
public interface NotificationService {

    /**
     * Creates and persists a party-related notification for the given account.
     *
     * @param accountId the recipient account's UUID
     * @param type      the notification type identifier
     * @param title     the notification title
     * @param body      the notification body text
     * @param partyId   the related party's database ID, or {@code null}
     * @param partyName the related party's name, or {@code null}
     * @param forumId   the related forum's database ID, or {@code null}
     */
    void create(UUID accountId, String type, String title, String body, Long partyId, String partyName, Long forumId);

    /**
     * Creates and persists a user-action notification (e.g. a reply or like) for the given recipient.
     *
     * @param recipientId the recipient account's UUID
     * @param type        the notification type identifier
     * @param title       the notification title
     * @param body        the notification body text
     * @param forumId     the related forum's database ID, or {@code null}
     * @param actorId     the UUID string of the user who triggered the notification
     * @param actorName   the display name of the user who triggered the notification
     */
    void createForUser(UUID recipientId, String type, String title, String body, Long forumId, String actorId, String actorName);

    /**
     * Returns the 50 most recent notifications for the given account.
     *
     * @param accountId the account's UUID
     * @return list of notifications, ordered newest first
     */
    List<NotificationDto> getForAccount(UUID accountId);

    /**
     * Returns the number of unread notifications for the given account.
     *
     * @param accountId the account's UUID
     * @return count of unread notifications
     */
    long getUnreadCount(UUID accountId);

    /**
     * Marks all unread notifications for the given account as read.
     *
     * @param accountId the account's UUID
     */
    void markAllRead(UUID accountId);
}
