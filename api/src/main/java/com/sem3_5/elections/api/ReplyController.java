package com.sem3_5.elections.api;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sem3_5.elections.dto.LikeResponse;
import com.sem3_5.elections.dto.ReplyRequest;
import com.sem3_5.elections.dto.ReplyResponse;
import com.sem3_5.elections.exceptions.ResourceNotFoundException;
import com.sem3_5.elections.security.JWToken;
import com.sem3_5.elections.service.ReplyService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST controller exposing reply endpoints.
 * 
 * @author Ali Bahadur
 */
@RestController
@RequestMapping("/replies")
@RequiredArgsConstructor
@Tag(name = "Replies", description = "Endpoints for managing forum replies")
public class ReplyController {
    private final ReplyService replyService;

    /**
     * Returns all replies posted by the currently authenticated user.
     *
     * @param jwtInfo the JWT of the authenticated user
     * @return list of the user's replies
     */
    @GetMapping("/me")
    @Operation(summary = "Get all replies by the currently authenticated user")
    public ResponseEntity<List<ReplyResponse>> getMyReplies(
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        return ResponseEntity.ok(replyService.getAllRepliesByAccountId(jwtInfo.getAccountId().toString()));
    }

    /**
     * Returns all replies for the given forum.
     *
     * @param forumId the forum's string ID
     * @param jwtInfo the JWT of the requesting user (optional)
     * @return list of replies for that forum
     */
    @GetMapping("/form/{forumId}")
    @Operation(summary = "Get all replies for a forum")
    public ResponseEntity<List<ReplyResponse>> getRepliesByForumId(@PathVariable String forumId,
            @RequestAttribute(required = false, name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        return ResponseEntity.ok(replyService.getAllRepliesByForumId(forumId, jwtInfo));
    }

    /**
     * Returns a specific reply by ID.
     *
     * @param id the reply's string ID
     * @return the reply, or 404 if not found
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get reply by ID")
    public ResponseEntity<ReplyResponse> getReplyById(@PathVariable String id) {
        ReplyResponse reply = replyService.getReplyById(id);
        if (reply == null) throw new ResourceNotFoundException("Reactie niet gevonden: " + id);
        return ResponseEntity.ok(reply);
    }

    /**
     * Creates a new reply on a forum.
     *
     * @param request the reply creation request
     * @param jwtInfo the JWT of the authenticated user
     * @return the created reply with status 201
     */
    @PostMapping
    @Operation(summary = "Create a new reply")
    public ResponseEntity<ReplyResponse> createReply(
            @Valid @RequestBody ReplyRequest request,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        ReplyResponse reply = replyService.createReply(request, jwtInfo);
        if (reply == null) throw new ResourceNotFoundException("Forum niet gevonden: " + request.getForumId());
        return ResponseEntity.status(201).body(reply);
    }

    /**
     * Toggles a like on a reply for the authenticated user.
     *
     * @param id      the reply's string ID
     * @param jwtInfo the JWT of the authenticated user
     * @return like status and total count, or 404 if not found
     */
    @PostMapping("/{id}/like")
    @Operation(summary = "Toggle like on a reply")
    public ResponseEntity<LikeResponse> toggleLike(@PathVariable String id,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        LikeResponse result = replyService.toggleLike(id, jwtInfo);
        if (result == null) throw new ResourceNotFoundException("Reactie niet gevonden: " + id);
        return ResponseEntity.ok(result);
    }

    /**
     * Updates an existing reply.
     *
     * @param id      the reply's string ID
     * @param request the update request
     * @param jwtInfo the JWT of the authenticated user (must be the author)
     * @return the updated reply, or 404 if not found
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update an existing reply")
    public ResponseEntity<ReplyResponse> updateReply(
            @PathVariable String id,
            @Valid @RequestBody ReplyRequest request,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        ReplyResponse reply = replyService.updateReply(id, request, jwtInfo);
        if (reply == null) throw new ResourceNotFoundException("Reactie niet gevonden: " + id);
        return ResponseEntity.ok(reply);
    }

    /**
     * Soft-deletes a reply.
     *
     * @param id      the reply's string ID
     * @param jwtInfo the JWT of the authenticated user (must be the author or admin)
     * @return the deleted reply, or 404 if not found
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a reply")
    public ResponseEntity<ReplyResponse> deleteReply(
            @PathVariable String id,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        ReplyResponse reply = replyService.deleteReply(id, jwtInfo);
        if (reply == null) throw new ResourceNotFoundException("Reactie niet gevonden: " + id);
        return ResponseEntity.ok(reply);
    }
}
