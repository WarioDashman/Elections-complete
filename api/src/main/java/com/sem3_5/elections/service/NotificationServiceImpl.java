package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.NotificationDto;
import com.sem3_5.elections.model.Notification;
import com.sem3_5.elections.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Implementation of {@link NotificationService} providing notification business logic.
 */
/**
 * Implementation of {@link NotificationService} providing Notification business logic.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    public void create(UUID accountId, String type, String title, String body,
                       Long partyId, String partyName, Long forumId) {
        notificationRepository.save(new Notification(accountId, type, title, body, partyId, partyName, forumId));
    }

    public void createForUser(UUID recipientId, String type, String title, String body,
                               Long forumId, String actorId, String actorName) {
        Notification n = new Notification(recipientId, type, title, body, null, null, forumId);
        n.setActorId(actorId);
        n.setActorName(actorName);
        notificationRepository.save(n);
    }

    public List<NotificationDto> getForAccount(UUID accountId) {
        return notificationRepository.findByAccountId(accountId).stream()
                .map(n -> new NotificationDto(
                        n.getId(), n.getType(), n.getTitle(), n.getBody(),
                        n.getPartyId(), n.getPartyName(), n.getForumId(),
                        n.getActorId(), n.getActorName(),
                        n.isRead(), n.getCreatedAt()))
                .toList();
    }

    public long getUnreadCount(UUID accountId) {
        return notificationRepository.countUnreadByAccountId(accountId);
    }

    public void markAllRead(UUID accountId) {
        notificationRepository.markAllReadByAccountId(accountId);
    }
}
