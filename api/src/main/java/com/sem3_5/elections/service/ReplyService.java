package com.sem3_5.elections.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sem3_5.elections.dto.ReplyRequest;
import com.sem3_5.elections.dto.ReplyResponse;
import com.sem3_5.elections.mapper.ReplyMapper;
import com.sem3_5.elections.model.Forum;
import com.sem3_5.elections.model.Reply;
import com.sem3_5.elections.repository.ForumRepository;
import com.sem3_5.elections.repository.ReplyRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ReplyService implements IReplyService {
    private final ReplyRepository replyRepository;
    private final ForumRepository forumRepository;
    private final ReplyMapper replyMapper;

    @Override
    public List<ReplyResponse> getAllRepliesByForumId(String forumId) {
        List<Reply> replies = replyRepository.findByForumId(forumId);
        return replyMapper.toResponseList(replies);
    }

    @Override
    public ReplyResponse getReplyById(String id) {
        Reply reply = replyRepository.findById(id);
        if (reply == null) return null;
        return replyMapper.toResponse(reply);
    }

    @Override
    public ReplyResponse createReply(ReplyRequest request) {
        Forum forum = forumRepository.findById(String.valueOf(request.getForumId()));
        if (forum == null) return null;

        Reply reply = replyMapper.toEntity(request, forum);
        return replyMapper.toResponse(replyRepository.save(reply));
    }

    @Override
    public ReplyResponse updateReply(String id, ReplyRequest request) {
        Reply reply = replyRepository.findById(id);
        if (reply == null) return null;

        reply.setContent(request.getContent());
        reply.setAuthor(request.getAuthor());
        return replyMapper.toResponse(replyRepository.save(reply));
    }

    @Override
    public ReplyResponse deleteReply(String id) {
        Reply reply = replyRepository.findById(id);
        if (reply == null) return null;
        replyRepository.deleteById(id);
        return replyMapper.toResponse(reply);
    }
}
