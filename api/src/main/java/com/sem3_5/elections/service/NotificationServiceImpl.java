package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.NotificationDto;
import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.model.Forum;
import com.sem3_5.elections.model.Notification;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.repository.AccountRepository;
import com.sem3_5.elections.repository.ForumRepository;
import com.sem3_5.elections.repository.NotificationRepository;
import com.sem3_5.elections.repository.PartyRepository;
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
    private final AccountRepository accountRepository;
    private final PartyRepository partyRepository;
    private final ForumRepository forumRepository;

    public void create(UUID accountId, String type, String title, String body,
                       Long partyId, String partyName, Long forumId) {
        Account account = accountRepository.findById(accountId.toString());
        Party party = partyId != null ? partyRepository.findByLongId(partyId) : null;
        Forum forum = forumId != null ? (Forum) forumRepository.findById(String.valueOf(forumId)) : null;

        Notification notification = new Notification();
        notification.setAccount(account);
        notification.setType(type);
        notification.setTitle(title);
        notification.setBody(body);
        notification.setParty(party);
        notification.setPartyName(partyName);
        notification.setForum(forum);
        notificationRepository.save(notification);
    }

    public void createForUser(UUID recipientId, String type, String title, String body,
                               Long forumId, String actorId, String actorName) {
        Account account = accountRepository.findById(recipientId.toString());
        Forum forum = forumId != null ? (Forum) forumRepository.findById(String.valueOf(forumId)) : null;
        Notification n = new Notification();
        n.setAccount(account);
        n.setType(type);
        n.setTitle(title);
        n.setBody(body);
        n.setForum(forum);
        n.setActorId(actorId);
        n.setActorName(actorName);
        notificationRepository.save(n);
    }

    public List<NotificationDto> getForAccount(UUID accountId) {
        return notificationRepository.findByAccountId(accountId).stream()
                .map(n -> new NotificationDto(
                        n.getId(), n.getType(), n.getTitle(), n.getBody(),
                        n.getParty() != null ? n.getParty().getId() : null,
                        n.getPartyName(),
                        n.getForum() != null ? n.getForum().getId() : null,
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
