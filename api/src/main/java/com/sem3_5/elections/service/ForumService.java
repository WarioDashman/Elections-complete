package com.sem3_5.elections.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sem3_5.elections.dto.ForumRequest;
import com.sem3_5.elections.dto.ForumResponse;
import com.sem3_5.elections.mapper.ForumMapper;
import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.model.Forum;
import com.sem3_5.elections.repository.AccountRepository;
import com.sem3_5.elections.repository.ForumRepository;
import com.sem3_5.elections.security.JWToken;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ForumService implements IForumService {
    private final ForumRepository forumRepository;
    private final ForumMapper forumMapper;
    private final AccountRepository accountRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ForumResponse> getAllForums() {
        return forumRepository.findAll()
                .stream()
                .filter(f -> !f.isDeleted())
                .map(forumMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ForumResponse getForumById(String id) {
        Forum forum = forumRepository.findById(id);
        if (forum == null || forum.isDeleted()) return null;
        return forumMapper.toResponse(forum);
    }

    @Override
    public ForumResponse createForum(ForumRequest request, JWToken jwtInfo) {
        if (jwtInfo.getAccountId() == null) return null;

        Account author = accountRepository.findById(jwtInfo.getAccountId().toString());
        if (author == null) return null;

        Forum forum = forumMapper.toEntity(request);
        forum.setAuthor(author);
        return forumMapper.toResponse(forumRepository.save(forum));
    }

    @Override
    public ForumResponse updateForum(String id, ForumRequest request, JWToken jwtInfo) {
        Forum forum = forumRepository.findById(id);
        if (forum == null) return null;

        if (jwtInfo.getAccountId().equals(forum.getAuthor().getId()) || jwtInfo.isAdmin()) {
            forum.setTitle(request.getTitle());
            forum.setDescription(request.getDescription());
            forum.setType(request.getType());
        }
        return forumMapper.toResponse(forumRepository.save(forum));
    }

    @Override
    public ForumResponse deleteForum(String id, JWToken jwtInfo) {
        Forum forum = forumRepository.findById(id);
        if (forum == null) return null;
        if (jwtInfo.isAdmin()) {
            forumRepository.deleteById(id);
        } else if (jwtInfo.getAccountId().equals(forum.getAuthor().getId())) {
            forum.setDeleted(true);
            forumRepository.save(forum);
        }
        return forumMapper.toResponse(forum);
    }
}
