package com.sem3_5.elections.service;

import java.util.List;

import com.sem3_5.elections.model.Forum;

public interface IForumService {

    List<Forum> getAllForums();

    Forum getForumById(String id);

    Forum createForum(String title, String description, String userName);
    
}
