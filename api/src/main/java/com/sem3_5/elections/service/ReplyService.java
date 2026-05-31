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

    /**
     * Returns all replies for the given forum, enriched with like status for the requesting user.
     *
     * @param forumId the forum's string ID
     * @param jwtInfo the JWT of the requesting user, or {@code null} if unauthenticated
     * @return list of reply responses for that forum
     */
    List<ReplyResponse> getAllRepliesByForumId(String forumId, JWToken jwtInfo);

    /**
     * Returns the reply with the given ID, or {@code null} if not found.
     *
     * @param id the reply's string ID
     * @return matching reply response, or {@code null}
     */
    ReplyResponse getReplyById(String id);

    /**
     * Creates a new reply on a forum.
     *
     * @param request the reply creation request
     * @param jwtInfo the JWT of the authenticated user creating the reply
     * @return the created reply response, or {@code null} if the forum was not found
     */
    ReplyResponse createReply(ReplyRequest request, JWToken jwtInfo);

    /**
     * Updates an existing reply.
     *
     * @param id      the reply's string ID
     * @param request the update request
     * @param jwtInfo the JWT of the authenticated user (must be the author)
     * @return the updated reply response, or {@code null} if not found
     */
    ReplyResponse updateReply(String id, ReplyRequest request, JWToken jwtInfo);

    /**
     * Soft-deletes a reply.
     *
     * @param id      the reply's string ID
     * @param jwtInfo the JWT of the authenticated user (must be the author or admin)
     * @return the deleted reply response, or {@code null} if not found
     */
    ReplyResponse deleteReply(String id, JWToken jwtInfo);

    /**
     * Toggles a like on a reply for the authenticated user.
     *
     * @param id      the reply's string ID
     * @param jwtInfo the JWT of the authenticated user
     * @return like status and total count, or {@code null} if the reply was not found
     */
    LikeResponse toggleLike(String id, JWToken jwtInfo);

    /**
     * Returns all non-deleted replies posted by the given account.
     *
     * @param accountId the author's UUID as a string
     * @return list of reply responses by that account
     */
    List<ReplyResponse> getAllRepliesByAccountId(String accountId);
}
