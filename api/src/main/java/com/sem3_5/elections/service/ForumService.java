package com.sem3_5.elections.service;

import java.util.List;

import org.springframework.stereotype.Service;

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
        List<Forum> forums = forumRepository.findAll();
        return forums;
    }

    @Override
    public Forum getForumById(String id) {
        Forum forum = forumRepository.findById(id);
        return forum;
    }

    @Override
    public Forum createForum(String title, String description, String userName) {
        Forum forum = new Forum();
        forum.setTitle(title);
        forum.setDescription(description);
        forum.setUserName(userName);
        return forumRepository.save(forum);
    }
}
