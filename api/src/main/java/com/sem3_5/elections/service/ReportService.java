package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.ReportRequest;
import com.sem3_5.elections.dto.ReportResponse;
import com.sem3_5.elections.security.JWToken;

/**
 * Service interface defining report business operations.
 */
public interface ReportService {

    /**
     * Creates a report for the given forum.
     *
     * @param forumId the forum's string ID
     * @param request the report request containing the reason
     * @param jwtInfo the JWT of the authenticated user making the report
     * @return the created report response, or {@code null} if the forum was not found
     */
    ReportResponse reportForum(String forumId, ReportRequest request, JWToken jwtInfo);

    /**
     * Creates a report for the given reply.
     *
     * @param replyId the reply's string ID
     * @param request the report request containing the reason
     * @param jwtInfo the JWT of the authenticated user making the report
     * @return the created report response, or {@code null} if the reply was not found
     */
    ReportResponse reportReply(String replyId, ReportRequest request, JWToken jwtInfo);
}
