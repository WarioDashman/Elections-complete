package com.sem3_5.elections.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sem3_5.elections.dto.ReplyRequest;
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

@Service
@RequiredArgsConstructor
@Transactional
public class ReplyService implements IReplyService {
    private final ReplyRepository replyRepository;
    private final ForumRepository forumRepository;
    private final ReplyMapper replyMapper;
    private final AccountRepository accountRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ReplyResponse> getAllRepliesByForumId(String forumId) {
        return replyRepository.findByForumId(forumId)
                .stream()
                .filter(r -> !r.isDeleted())
                .map(replyMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ReplyResponse getReplyById(String id) {
        Reply reply = replyRepository.findById(id);
        if (reply == null || reply.isDeleted()) return null;
        return replyMapper.toResponse(reply);
    }

    @Override
    public ReplyResponse createReply(ReplyRequest request, JWToken jwtInfo) {
        if (jwtInfo.getAccountId() == null) return null;

        Account author = accountRepository.findById(jwtInfo.getAccountId().toString());
        if (author == null) return null;

        Forum forum = forumRepository.findById(String.valueOf(request.getForumId()));
        if (forum == null) return null;

        Reply reply = replyMapper.toEntity(request, forum);
        reply.setAuthor(author);
        return replyMapper.toResponse(replyRepository.save(reply));
    }

    @Override
    public ReplyResponse updateReply(String id, ReplyRequest request, JWToken jwtInfo) {
        Reply reply = replyRepository.findById(id);
        if (reply == null) return null;

        if (jwtInfo.getAccountId().equals(reply.getAuthor().getId()) || jwtInfo.isAdmin()) {
            reply.setContent(request.getContent());
        }
        return replyMapper.toResponse(replyRepository.save(reply));
    }

    @Override
    public ReplyResponse deleteReply(String id, JWToken jwtInfo) {
        Reply reply = replyRepository.findById(id);
        if (reply == null) return null;

        if (jwtInfo.isAdmin()) {
            replyRepository.deleteById(id);
        } else if (jwtInfo.getAccountId().equals(reply.getAuthor().getId())) {
            reply.setDeleted(true);
            replyRepository.save(reply);
        }
        return replyMapper.toResponse(reply);
    }
}
