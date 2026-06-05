package com.sem3_5.elections.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sem3_5.elections.dto.LikeResponse;
import com.sem3_5.elections.dto.ReplyRequest;
import com.sem3_5.elections.exceptions.ResourceNotFoundException;
import com.sem3_5.elections.exceptions.UnAuthorizedException;
import com.sem3_5.elections.dto.ReplyResponse;
import com.sem3_5.elections.mapper.ReplyMapper;
import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.model.Forum;
import com.sem3_5.elections.model.Reply;
import com.sem3_5.elections.repository.AccountRepository;
import com.sem3_5.elections.repository.ForumRepository;
import com.sem3_5.elections.repository.ReplyRepository;
import com.sem3_5.elections.security.JWToken;

import lombok.RequiredArgsConstructor;

/**
 * Implementation of {@link ReplyService} providing reply business logic.
 */
/**
 * Implementation of {@link ReplyService} providing Reply business logic.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ReplyServiceImpl implements ReplyService {
    private final ReplyRepository replyRepository;
    private final ForumRepository forumRepository;
    private final ReplyMapper replyMapper;
    private final AccountRepository accountRepository;
    private final EmailService emailService;

    @Override
    public List<ReplyResponse> getAllRepliesByForumId(String forumId, JWToken jwtInfo) {
        return replyRepository.findByForumId(forumId)
                .stream()
                .filter(r -> !r.isDeleted() && r.getReported() < 4)
                .map(r -> toResponseWithLike(r, jwtInfo))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ReplyResponse getReplyById(String id) {
        Reply reply = replyRepository.findById(id);
        if (reply == null || reply.isDeleted() || reply.getReported() >= 4)
            throw new ResourceNotFoundException("Reactie niet gevonden: " + id);
        return replyMapper.toResponse(reply);
    }

    @Override
    public ReplyResponse createReply(ReplyRequest request, JWToken jwtInfo) {
        if (jwtInfo.getAccountId() == null) throw new UnAuthorizedException("Not authenticated.");

        Account author = accountRepository.findById(jwtInfo.getAccountId().toString());
        if (author == null) throw new UnAuthorizedException("Account not found.");

        Forum forum = forumRepository.findById(String.valueOf(request.getForumId()));
        if (forum == null) throw new ResourceNotFoundException("Forum niet gevonden: " + request.getForumId());

        Reply reply = replyMapper.toEntity(request, forum);
        reply.setAuthor(author);

        if (request.getParentReplyId() != null) {
            Reply parent = replyRepository.findById(String.valueOf(request.getParentReplyId()));
            if (parent != null && !parent.isDeleted()) {
                reply.setParentReply(parent);
            }
        }

        ReplyResponse saved = toResponseWithLike(replyRepository.save(reply), jwtInfo);

        // Email forum author when someone replies to their forum
        Account forumAuthor = forum.getAuthor();
        if (forumAuthor != null
                && forumAuthor.isEmailReplies()
                && !forumAuthor.getId().equals(author.getId())
                && forumAuthor.getEmail() != null && !forumAuthor.getEmail().isBlank()) {
            emailService.sendReplyNotification(
                    forumAuthor.getEmail(), forumAuthor.getName(),
                    forum.getTitle(), forum.getId(),
                    author.getName());
        }

        // Email parent reply author when someone replies to their reply
        if (reply.getParentReply() != null) {
            Account parentAuthor = reply.getParentReply().getAuthor();
            if (parentAuthor != null
                    && parentAuthor.isEmailReplies()
                    && !parentAuthor.getId().equals(author.getId())
                    // avoid double-emailing if parent reply author == forum author
                    && !parentAuthor.getId().equals(forumAuthor != null ? forumAuthor.getId() : null)
                    && parentAuthor.getEmail() != null && !parentAuthor.getEmail().isBlank()) {
                emailService.sendReplyToReplyNotification(
                        parentAuthor.getEmail(), parentAuthor.getName(),
                        author.getName(), forum.getTitle(), forum.getId());
            }
        }

        return saved;
    }

    @Override
    public ReplyResponse updateReply(String id, ReplyRequest request, JWToken jwtInfo) {
        Reply reply = replyRepository.findById(id);
        if (reply == null) throw new ResourceNotFoundException("Reactie niet gevonden: " + id);

        if (jwtInfo.getAccountId().equals(reply.getAuthor().getId()) || jwtInfo.isAdmin()) {
            reply.setContent(request.getContent());
        }
        return toResponseWithLike(replyRepository.save(reply), jwtInfo);
    }

    @Override
    public ReplyResponse deleteReply(String id, JWToken jwtInfo) {
        Reply reply = replyRepository.findById(id);
        if (reply == null) throw new ResourceNotFoundException("Reactie niet gevonden: " + id);

        if (jwtInfo.isAdmin()) {
            replyRepository.deleteById(id);
        } else if (jwtInfo.getAccountId().equals(reply.getAuthor().getId())) {
            reply.setDeleted(true);
            replyRepository.save(reply);
        }
        return replyMapper.toResponse(reply);
    }

    @Override
    public LikeResponse toggleLike(String id, JWToken jwtInfo) {
        Reply reply = replyRepository.findById(id);
        if (reply == null || reply.isDeleted())
            throw new ResourceNotFoundException("Reactie niet gevonden: " + id);

        Account account = accountRepository.findById(jwtInfo.getAccountId().toString());
        if (account == null) throw new UnAuthorizedException("Account not found.");

        UUID accountId = jwtInfo.getAccountId();
        boolean alreadyLiked = reply.getLikedBy().stream()
                .anyMatch(a -> a.getId().equals(accountId));

        if (alreadyLiked) {
            reply.getLikedBy().removeIf(a -> a.getId().equals(accountId));
        } else {
            reply.getLikedBy().add(account);

            // Email reply author when someone likes their reply
            Account replyAuthor = reply.getAuthor();
            Forum forum = reply.getForum();
            if (replyAuthor != null
                    && replyAuthor.isEmailLikes()
                    && !replyAuthor.getId().equals(accountId)
                    && replyAuthor.getEmail() != null && !replyAuthor.getEmail().isBlank()
                    && forum != null) {
                emailService.sendReplyLikeNotification(
                        replyAuthor.getEmail(), replyAuthor.getName(),
                        account.getName(), forum.getTitle(), forum.getId());
            }
        }
        replyRepository.save(reply);
        return new LikeResponse(reply.getLikedBy().size(), !alreadyLiked);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReplyResponse> getAllRepliesByAccountId(String accountId) {
        return replyRepository.findByAuthorId(accountId)
                .stream()
                .map(replyMapper::toResponse)
                .toList();
    }

    private ReplyResponse toResponseWithLike(Reply reply, JWToken jwtInfo) {
        ReplyResponse response = replyMapper.toResponse(reply);
        if (jwtInfo != null) {
            UUID accountId = jwtInfo.getAccountId();
            boolean liked = reply.getLikedBy().stream().anyMatch(a -> a.getId().equals(accountId));
            response.setLikedByMe(liked);
        }
        return response;
    }
}
