package com.sem3_5.elections.service;

import java.util.List;

import com.sem3_5.elections.dto.ForumRequest;
import com.sem3_5.elections.dto.ForumResponse;

public interface IForumService {

    List<ForumResponse> getAllForums();

    ForumResponse getForumById(String id);

    ForumResponse createForum(ForumRequest request);

    ForumResponse updateForum(String id, ForumRequest request);

    ForumResponse deleteForum(String id);
}
