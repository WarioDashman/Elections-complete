package com.sem3_5.elections.service;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sem3_5.elections.dto.ForumRequest;
import com.sem3_5.elections.dto.ForumResponse;
import com.sem3_5.elections.exceptions.ResourceNotFoundException;
import com.sem3_5.elections.exceptions.UnAuthorizedException;
import com.sem3_5.elections.dto.LikeResponse;
import com.sem3_5.elections.dto.PagedResponse;
import com.sem3_5.elections.mapper.ForumMapper;
import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Forum;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.repository.AccountRepository;
import com.sem3_5.elections.repository.ElectionRepository;
import com.sem3_5.elections.repository.ForumRepository;
import com.sem3_5.elections.repository.PartyRepository;
import com.sem3_5.elections.security.JWToken;

import lombok.RequiredArgsConstructor;

/**
 * Implementation of {@link ForumService} providing forum business logic.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ForumServiceImpl implements ForumService {
    private final ForumRepository forumRepository;
    private final ForumMapper forumMapper;
    private final AccountRepository accountRepository;
    private final EmailService emailService;
    private final PartyFollowService partyFollowService;
    private final NotificationService notificationService;
    private final PartyRepository partyRepository;
    private final ElectionRepository electionRepository;
    private final UserFollowService userFollowService;

    @Override
    public List<ForumResponse> getAllForums(JWToken jwtInfo) {
        return forumRepository.findAll()
                .stream()
                .filter(f -> !f.isDeleted() && f.getReported() < 4)
                .map(f -> toResponseWithLike(f, jwtInfo))
                .toList();
    }

    @Override
    public PagedResponse<ForumResponse> getForumsPaged(
            String search, String type, String authorId, String electionId,
            String sortBy, Pageable pageable, JWToken jwtInfo) {

        String searchParam = (search != null && !search.isBlank()) ? search.trim() : null;
        String typeParam = (type != null && !type.isBlank()) ? type : null;
        String electionParam = (electionId != null && !electionId.isBlank()) ? electionId : null;
        UUID authorUuid = null;
        if (authorId != null && !authorId.isBlank()) {
            try { authorUuid = UUID.fromString(authorId); } catch (IllegalArgumentException ignored) {}
        }

        List<Forum> forums = forumRepository.findPaged(searchParam, typeParam, authorUuid, electionParam, sortBy, pageable);
        long total = forumRepository.countFiltered(searchParam, typeParam, authorUuid, electionParam);

        List<ForumResponse> content = forums.stream()
                .map(f -> toResponseWithLike(f, jwtInfo))
                .toList();

        return PagedResponse.of(content, pageable.getPageNumber(), pageable.getPageSize(), total);
    }

    @Override
    public ForumResponse getForumById(String id, JWToken jwtInfo) {
        Forum forum = forumRepository.findById(id);
        if (forum == null || forum.isDeleted() || forum.getReported() >= 4)
            throw new ResourceNotFoundException("Forum niet gevonden: " + id);
        forum.setViewCount(forum.getViewCount() + 1);
        forumRepository.save(forum);
        return toResponseWithLike(forum, jwtInfo);
    }

    @Override
    public ForumResponse createForum(ForumRequest request, JWToken jwtInfo) {
        if (jwtInfo.getAccountId() == null) throw new UnAuthorizedException("Not authenticated.");

        Account author = accountRepository.findById(jwtInfo.getAccountId().toString());
        if (author == null) throw new UnAuthorizedException("Account not found.");

        Forum forum = forumMapper.toEntity(request);
        forum.setAuthor(author);
        if (request.getElectionId() != null) {
            Election election = electionRepository.findById(request.getElectionId());
            forum.setElection(election);
        }
        if (request.getPartyId() != null) {
            Party party = partyRepository.findByLongId(request.getPartyId());
            forum.setParty(party);
        }
        Forum saved = forumRepository.save(forum);

        if (saved.getParty() != null) {
            Party party = saved.getParty();
            String partyName = party.getName();
            partyFollowService.getFollowers(party.getId()).forEach(followerId ->
                notificationService.create(
                        followerId,
                        "PARTY_FORUM",
                        "Nieuw forumbericht over " + partyName,
                        author.getName() + " plaatste: \"" + saved.getTitle() + "\"",
                        party.getId(), partyName, saved.getId()
                )
            );
        }

        // Notify users who follow the author (in-app + email)
        userFollowService.getFollowerIds(author.getId()).forEach(followerId -> {
            if (!followerId.equals(jwtInfo.getAccountId())) {
                notificationService.createForUser(
                        followerId,
                        "USER_FORUM",
                        author.getName() + " plaatste een nieuw forum",
                        "\"" + saved.getTitle() + "\"",
                        saved.getId(),
                        author.getId().toString(),
                        author.getName()
                );

                // Also send email if the follower has emailFollowed enabled
                Account follower = accountRepository.findById(followerId.toString());
                if (follower != null
                        && follower.isEmailFollowed()
                        && follower.getEmail() != null && !follower.getEmail().isBlank()) {
                    emailService.sendFollowedUserForumNotification(
                            follower.getEmail(), follower.getName(),
                            author.getName(), saved.getTitle(), saved.getId());
                }
            }
        });

        return toResponseWithLike(saved, jwtInfo);
    }

    @Override
    public ForumResponse updateForum(String id, ForumRequest request, JWToken jwtInfo) {
        Forum forum = forumRepository.findById(id);
        if (forum == null) throw new ResourceNotFoundException("Forum niet gevonden: " + id);

        if (jwtInfo.getAccountId().equals(forum.getAuthor().getId()) || jwtInfo.isAdmin()) {
            forum.setTitle(request.getTitle());
            forum.setDescription(request.getDescription());
            forum.setType(request.getType());
        }
        return toResponseWithLike(forumRepository.save(forum), jwtInfo);
    }

    @Override
    public ForumResponse deleteForum(String id, JWToken jwtInfo) {
        Forum forum = forumRepository.findById(id);
        if (forum == null) throw new ResourceNotFoundException("Forum niet gevonden: " + id);
        if (jwtInfo.isAdmin()) {
            forumRepository.deleteById(id);
        } else if (jwtInfo.getAccountId().equals(forum.getAuthor().getId())) {
            forum.setDeleted(true);
            forumRepository.save(forum);
        }
        return forumMapper.toResponse(forum);
    }

    @Override
    public LikeResponse toggleLike(String id, JWToken jwtInfo) {
        Forum forum = forumRepository.findById(id);
        if (forum == null || forum.isDeleted() || forum.getReported() >= 4)
            throw new ResourceNotFoundException("Forum niet gevonden: " + id);

        Account account = accountRepository.findById(jwtInfo.getAccountId().toString());
        if (account == null) throw new UnAuthorizedException("Account not found.");

        UUID accountId = jwtInfo.getAccountId();
        boolean alreadyLiked = forum.getLikedBy().stream()
                .anyMatch(a -> a.getId().equals(accountId));

        if (alreadyLiked) {
            forum.getLikedBy().removeIf(a -> a.getId().equals(accountId));
        } else {
            forum.getLikedBy().add(account);
            Account forumAuthor = forum.getAuthor();
            if (forumAuthor != null
                    && forumAuthor.isEmailLikes()
                    && !forumAuthor.getId().equals(accountId)
                    && forumAuthor.getEmail() != null && !forumAuthor.getEmail().isBlank()) {
                emailService.sendLikeNotification(
                        forumAuthor.getEmail(), forumAuthor.getName(),
                        forum.getTitle(), forum.getId(),
                        account.getName());
            }
        }
        forumRepository.save(forum);
        return new LikeResponse(forum.getLikedBy().size(), !alreadyLiked);
    }

    private ForumResponse toResponseWithLike(Forum forum, JWToken jwtInfo) {
        ForumResponse response = forumMapper.toResponse(forum);
        if (jwtInfo != null) {
            UUID accountId = jwtInfo.getAccountId();
            boolean liked = forum.getLikedBy().stream().anyMatch(a -> a.getId().equals(accountId));
            response.setLikedByMe(liked);
        }
        return response;
    }
}
