package com.sem3_5.elections.api;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sem3_5.elections.dto.ForumRequest;
import com.sem3_5.elections.dto.ForumResponse;
import com.sem3_5.elections.dto.LikeResponse;
import com.sem3_5.elections.dto.PagedResponse;
import com.sem3_5.elections.exceptions.ResourceNotFoundException;
import com.sem3_5.elections.security.JWToken;
import com.sem3_5.elections.service.ForumService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST controller exposing endpoints for managing political discussion forums.
 *
 * <p>Endpoints in this controller allow clients to create, retrieve, update, and delete forums, as well as like/unlike forums. Some endpoints require authentication and will return 404 if the specified forum is not found or if the user does not have access.</p>
 *
 * @author Ali Bahadur
 */
@RestController
@RequestMapping("/forums")
@RequiredArgsConstructor
@Tag(name = "Forums", description = "Endpoints for managing political discussion forums")
public class ForumController {
    private final ForumService forumService;

    /**
     * Returns a filtered, sorted page of forums.
     *
     * @param search     optional search term matched against title and description
     * @param type       optional forum type filter
     * @param authorId   optional author UUID filter
     * @param electionId optional election ID filter
     * @param sort       sort order: "newest" (default), "likes", or "replies"
     * @param page       zero-based page number (default 0)
     * @param size       number of results per page (default 10)
     * @param jwtInfo    the JWT of the requesting user (optional)
     * @return paged response containing forums and pagination metadata
     */
    @GetMapping
    @Operation(summary = "Get forums (paginated)")
    public ResponseEntity<PagedResponse<ForumResponse>> getForums(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String authorId,
            @RequestParam(required = false) String electionId,
            @RequestParam(defaultValue = "newest") String sortBy,
            @PageableDefault(size = 10) Pageable pageable,
            @RequestAttribute(required = false, name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        return ResponseEntity.ok(
                forumService.getForumsPaged(search, type, authorId, electionId, sortBy, pageable, jwtInfo));
    }

    /**
     * Returns a specific forum by its ID.
     *
     * @param id the ID of the forum to retrieve
     * @param jwtInfo the JWT token information extracted from the request
     * @return the forum with the specified ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get forum by ID")
    public ResponseEntity<ForumResponse> getForumById(@PathVariable String id,
            @RequestAttribute(required = false, name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        ForumResponse forum = forumService.getForumById(id, jwtInfo);
        if (forum == null) throw new ResourceNotFoundException("Forum niet gevonden: " + id);
        return ResponseEntity.ok(forum);
    }

    /**
     * Creates a new forum with the provided details.
     *
     * @param request the forum creation request containing title, content, election ID, etc.
     * @param jwtInfo the JWT token information extracted from the request
     * @return the created forum
     */
    @PostMapping
    @Operation(summary = "Create a new forum")
    public ResponseEntity<ForumResponse> createForum(@Valid @RequestBody ForumRequest request,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        return ResponseEntity.status(201).body(forumService.createForum(request, jwtInfo));
    }

    /**
     * Toggles a like on a forum for the current user. If the user has already liked the forum, this will remove the like; if not, it will add a like.
     *
     * @param id the ID of the forum to like/unlike
     * @param jwtInfo the JWT token information extracted from the request
     * @return the updated like status and total likes for the forum
     */
    @PostMapping("/{id}/like")
    @Operation(summary = "Toggle like on a forum")
    public ResponseEntity<LikeResponse> toggleLike(@PathVariable String id,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        LikeResponse result = forumService.toggleLike(id, jwtInfo);
        if (result == null) throw new ResourceNotFoundException("Forum niet gevonden: " + id);
        return ResponseEntity.ok(result);
    }

    /**
     * Updates an existing forum with the provided details.
     *
     * @param id the ID of the forum to update
     * @param request the forum update request containing updated title, content, etc.
     * @param jwtInfo the JWT token information extracted from the request
     * @return the updated forum
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update an existing forum")
    public ResponseEntity<ForumResponse> updateForum(@PathVariable String id,
            @Valid @RequestBody ForumRequest request,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        ForumResponse forum = forumService.updateForum(id, request, jwtInfo);
        if (forum == null) throw new ResourceNotFoundException("Forum niet gevonden: " + id);
        return ResponseEntity.ok(forum);
    }

    /**
     * Deletes a forum by its ID.
     *
     * @param id the ID of the forum to delete
     * @param jwtInfo the JWT token information extracted from the request
     * @return the deleted forum
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a forum")
    public ResponseEntity<ForumResponse> deleteForum(@PathVariable String id,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        ForumResponse forum = forumService.deleteForum(id, jwtInfo);
        if (forum == null) throw new ResourceNotFoundException("Forum niet gevonden: " + id);
        return ResponseEntity.ok(forum);
    }
}
