package com.sem3_5.elections.service;

import java.util.List;

import com.sem3_5.elections.dto.ReplyRequest;
import com.sem3_5.elections.dto.ReplyResponse;
import com.sem3_5.elections.security.JWToken;

public interface IReplyService {

    List<ReplyResponse> getAllRepliesByForumId(String forumId);

    ReplyResponse getReplyById(String id);

    ReplyResponse createReply(ReplyRequest request, JWToken jwtInfo);

    ReplyResponse updateReply(String id, ReplyRequest request, JWToken jwtInfo);

    ReplyResponse deleteReply(String id, JWToken jwtInfo);
}
