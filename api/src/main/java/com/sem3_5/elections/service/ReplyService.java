package com.sem3_5.elections.service;

import java.util.List;

import com.sem3_5.elections.dto.LikeResponse;
import com.sem3_5.elections.dto.ReplyRequest;
import com.sem3_5.elections.dto.ReplyResponse;
import com.sem3_5.elections.security.JWToken;

/**
 * Service interface defining reply business operations.
 */
public interface ReplyService {

    List<ReplyResponse> getAllRepliesByForumId(String forumId, JWToken jwtInfo);

    ReplyResponse getReplyById(String id);

    ReplyResponse createReply(ReplyRequest request, JWToken jwtInfo);

    ReplyResponse updateReply(String id, ReplyRequest request, JWToken jwtInfo);

    ReplyResponse deleteReply(String id, JWToken jwtInfo);

    LikeResponse toggleLike(String id, JWToken jwtInfo);

    List<ReplyResponse> getAllRepliesByAccountId(String accountId);
}
