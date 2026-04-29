package com.sem3_5.elections.service;

import java.util.List;

import com.sem3_5.elections.dto.ForumRequest;
import com.sem3_5.elections.dto.ForumResponse;
import com.sem3_5.elections.security.JWToken;

public interface IForumService {

    List<ForumResponse> getAllForums();

    ForumResponse getForumById(String id);

    ForumResponse createForum(ForumRequest request, JWToken jwtInfo);

    ForumResponse updateForum(String id, ForumRequest request, JWToken jwtInfo);

    ForumResponse deleteForum(String id, JWToken jwtInfo);
}
