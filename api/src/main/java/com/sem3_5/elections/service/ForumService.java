package com.sem3_5.elections.service;

import java.util.List;

import org.springframework.data.domain.Pageable;

import com.sem3_5.elections.dto.ForumRequest;
import com.sem3_5.elections.dto.ForumResponse;
import com.sem3_5.elections.dto.LikeResponse;
import com.sem3_5.elections.dto.PagedResponse;
import com.sem3_5.elections.security.JWToken;

/**
 * Service interface defining forum business operations.
 */
public interface ForumService {

    /**
     * Returns all non-deleted forums enriched with like status for the requesting user.
     *
     * @param jwtInfo the JWT of the requesting user, or {@code null} if unauthenticated
     * @return list of all forum responses
     */
    List<ForumResponse> getAllForums(JWToken jwtInfo);

    /**
     * Returns a filtered, sorted page of forums.
     *
     * @param search     optional search term matched against title and description
     * @param type       optional forum type filter
     * @param authorId   optional author UUID filter
     * @param electionId optional election ID filter
     * @param sortBy     sort order: "newest" (default), "likes", or "replies"
     * @param pageable   page number and page size (Spring Pageable from request params)
     * @param jwtInfo    the JWT of the requesting user, or {@code null} if unauthenticated
     * @return paged response containing forums and pagination metadata
     */
    PagedResponse<ForumResponse> getForumsPaged(
            String search, String type, String authorId, String electionId,
            String sortBy, Pageable pageable, JWToken jwtInfo);

    /**
     * Returns the forum with the given ID, or {@code null} if not found.
     *
     * @param id      the forum's string ID
     * @param jwtInfo the JWT of the requesting user, or {@code null} if unauthenticated
     * @return matching forum response, or {@code null}
     */
    ForumResponse getForumById(String id, JWToken jwtInfo);

    /**
     * Creates a new forum.
     *
     * @param request the forum creation request
     * @param jwtInfo the JWT of the authenticated user creating the forum
     * @return the created forum response
     */
    ForumResponse createForum(ForumRequest request, JWToken jwtInfo);

    /**
     * Updates an existing forum.
     *
     * @param id      the forum's string ID
     * @param request the update request
     * @param jwtInfo the JWT of the authenticated user (must be the author)
     * @return the updated forum response, or {@code null} if not found
     */
    ForumResponse updateForum(String id, ForumRequest request, JWToken jwtInfo);

    /**
     * Soft-deletes a forum.
     *
     * @param id      the forum's string ID
     * @param jwtInfo the JWT of the authenticated user (must be the author or admin)
     * @return the deleted forum response, or {@code null} if not found
     */
    ForumResponse deleteForum(String id, JWToken jwtInfo);

    /**
     * Toggles a like on a forum for the authenticated user.
     *
     * @param id      the forum's string ID
     * @param jwtInfo the JWT of the authenticated user
     * @return like status and total count, or {@code null} if the forum was not found
     */
    LikeResponse toggleLike(String id, JWToken jwtInfo);
}
