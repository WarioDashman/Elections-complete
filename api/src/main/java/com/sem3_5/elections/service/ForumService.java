package com.sem3_5.elections.service;

import java.util.List;

import com.sem3_5.elections.dto.ForumRequest;
import com.sem3_5.elections.dto.ForumResponse;
import com.sem3_5.elections.dto.LikeResponse;
import com.sem3_5.elections.dto.PagedResponse;
import com.sem3_5.elections.security.JWToken;

/**
 * Service interface defining forum business operations.
 */
public interface ForumService {

    List<ForumResponse> getAllForums(JWToken jwtInfo);

    PagedResponse<ForumResponse> getForumsPaged(
            String search, String type, String authorId, String electionId,
            String sort, int page, int size, JWToken jwtInfo);

    ForumResponse getForumById(String id, JWToken jwtInfo);

    ForumResponse createForum(ForumRequest request, JWToken jwtInfo);

    ForumResponse updateForum(String id, ForumRequest request, JWToken jwtInfo);

    ForumResponse deleteForum(String id, JWToken jwtInfo);

    LikeResponse toggleLike(String id, JWToken jwtInfo);
}
