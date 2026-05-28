package com.sem3_5.elections.api;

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
 * REST controller exposing forum endpoints.
 * 
 * @author Ali Bahadur
 */
@RestController
@RequestMapping("/forums")
@RequiredArgsConstructor
@Tag(name = "Forums", description = "Endpoints for managing political discussion forums")
public class ForumController {
    private final ForumService forumService;

    @GetMapping
    @Operation(summary = "Get forums (paginated)")
    public ResponseEntity<PagedResponse<ForumResponse>> getForums(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String authorId,
            @RequestParam(required = false) String electionId,
            @RequestParam(defaultValue = "newest") String sort,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestAttribute(required = false, name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        return ResponseEntity.ok(
                forumService.getForumsPaged(search, type, authorId, electionId, sort, page, size, jwtInfo));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get forum by ID")
    public ResponseEntity<ForumResponse> getForumById(@PathVariable String id,
            @RequestAttribute(required = false, name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        ForumResponse forum = forumService.getForumById(id, jwtInfo);
        if (forum == null) throw new ResourceNotFoundException("Forum niet gevonden: " + id);
        return ResponseEntity.ok(forum);
    }

    @PostMapping
    @Operation(summary = "Create a new forum")
    public ResponseEntity<ForumResponse> createForum(@Valid @RequestBody ForumRequest request,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        return ResponseEntity.status(201).body(forumService.createForum(request, jwtInfo));
    }

    @PostMapping("/{id}/like")
    @Operation(summary = "Toggle like on a forum")
    public ResponseEntity<LikeResponse> toggleLike(@PathVariable String id,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        LikeResponse result = forumService.toggleLike(id, jwtInfo);
        if (result == null) throw new ResourceNotFoundException("Forum niet gevonden: " + id);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing forum")
    public ResponseEntity<ForumResponse> updateForum(@PathVariable String id,
            @Valid @RequestBody ForumRequest request,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        ForumResponse forum = forumService.updateForum(id, request, jwtInfo);
        if (forum == null) throw new ResourceNotFoundException("Forum niet gevonden: " + id);
        return ResponseEntity.ok(forum);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a forum")
    public ResponseEntity<ForumResponse> deleteForum(@PathVariable String id,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        ForumResponse forum = forumService.deleteForum(id, jwtInfo);
        if (forum == null) throw new ResourceNotFoundException("Forum niet gevonden: " + id);
        return ResponseEntity.ok(forum);
    }
}
