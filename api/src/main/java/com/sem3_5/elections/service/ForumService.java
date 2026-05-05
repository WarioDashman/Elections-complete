package com.sem3_5.elections.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sem3_5.elections.dto.ForumRequest;
import com.sem3_5.elections.dto.ForumResponse;
import com.sem3_5.elections.mapper.ForumMapper;
import com.sem3_5.elections.model.Forum;
import com.sem3_5.elections.repository.ForumRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ForumService implements IForumService {
    private final ForumRepository forumRepository;
    private final ForumMapper forumMapper;

    @Override
    public List<ForumResponse> getAllForums() {
        return forumRepository.findAll()
                .stream()
                .map(forumMapper::toResponse)
                .toList();
    }

    @Override
    public ForumResponse getForumById(String id) {
        Forum forum = forumRepository.findById(id);
        if (forum == null) return null;
        return forumMapper.toResponse(forum);
    }

    @Override
    public ForumResponse createForum(ForumRequest request) {
        Forum forum = forumMapper.toEntity(request);
        return forumMapper.toResponse(forumRepository.save(forum));
    }

    @Override
    public ForumResponse updateForum(String id, ForumRequest request) {
        Forum forum = forumRepository.findById(id);
        if (forum == null) return null;
        forum.setTitle(request.getTitle());
        forum.setDescription(request.getDescription());
        forum.setType(request.getType());
        forum.setAuthor(request.getAuthor());
        return forumMapper.toResponse(forumRepository.save(forum));
    }

    @Override
    public ForumResponse deleteForum(String id) {
        Forum forum = forumRepository.findById(id);
        if (forum == null) return null;
        forumRepository.deleteById(id);
        return forumMapper.toResponse(forum);
    }
}
