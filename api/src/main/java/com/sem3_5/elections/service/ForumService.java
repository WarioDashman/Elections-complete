package com.sem3_5.elections.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sem3_5.elections.dto.ForumRequest;
import com.sem3_5.elections.model.Forum;
import com.sem3_5.elections.repository.ForumRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ForumService implements IForumService {
    private final ForumRepository forumRepository;

    @Override
    public List<Forum> getAllForums() {
        return forumRepository.findAll();
    }

    @Override
    public Forum getForumById(String id) {
        return forumRepository.findById(id);
    }

    @Override
    public Forum createForum(ForumRequest request) {
        Forum forum = new Forum();
        forum.setTitle(request.getTitle());
        forum.setDescription(request.getDescription());
        forum.setUserName(request.getUserName());
        return forumRepository.save(forum);
    }

    @Override
    public Forum updateForum(String id, ForumRequest request) {
        Forum forum = forumRepository.findById(id);
        if (forum == null) return null;
        forum.setTitle(request.getTitle());
        forum.setDescription(request.getDescription());
        forum.setUserName(request.getUserName());
        return forumRepository.save(forum);
    }

    @Override
    public Forum deleteForum(String id) {
        return forumRepository.deleteById(id);
    }
}
