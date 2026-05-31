package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.ReportRequest;
import com.sem3_5.elections.dto.ReportResponse;
import com.sem3_5.elections.security.JWToken;

/**
 * Service interface defining report business operations.
 */
public interface ReportService {

    ReportResponse reportForum(String forumId, ReportRequest request, JWToken jwtInfo);

    ReportResponse reportReply(String replyId, ReportRequest request, JWToken jwtInfo);
}
