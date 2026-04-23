package com.sem3_5.elections.service;

import java.util.List;

import com.sem3_5.elections.dto.ReplyRequest;
import com.sem3_5.elections.dto.ReplyResponse;

public interface IReplyService {

    List<ReplyResponse> getAllRepliesByForumId(String forumId);

    ReplyResponse getReplyById(String id);

    ReplyResponse createReply(ReplyRequest request);

    ReplyResponse updateReply(String id, ReplyRequest request);

    ReplyResponse deleteReply(String id);
}
