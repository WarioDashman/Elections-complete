package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.NotificationDto;

import java.util.List;
import java.util.UUID;

/**
 * Service interface defining notification business operations.
 */
public interface NotificationService {
    void create(UUID accountId, String type, String title, String body, Long partyId, String partyName, Long forumId);
    void createForUser(UUID recipientId, String type, String title, String body, Long forumId, String actorId, String actorName);
    List<NotificationDto> getForAccount(UUID accountId);
    long getUnreadCount(UUID accountId);
    void markAllRead(UUID accountId);
}
