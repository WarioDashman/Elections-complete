package com.sem3_5.elections.api;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sem3_5.elections.dto.ForumRequest;
import com.sem3_5.elections.dto.ForumResponse;
import com.sem3_5.elections.exceptions.ResourceNotFoundException;
import com.sem3_5.elections.service.IForumService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/forums")
@RequiredArgsConstructor
public class ForumController {
    private final IForumService forumService;

    @GetMapping
    public ResponseEntity<List<ForumResponse>> getForums() {
        return ResponseEntity.ok(forumService.getAllForums());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ForumResponse> getForumById(@PathVariable String id) {
        ForumResponse forum = forumService.getForumById(id);
        if (forum == null) throw new ResourceNotFoundException("Forum niet gevonden: " + id);
        return ResponseEntity.ok(forum);
    }

    @PostMapping
    public ResponseEntity<ForumResponse> createForum(@Valid @RequestBody ForumRequest request) {
        return ResponseEntity.status(201).body(forumService.createForum(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ForumResponse> updateForum(@PathVariable String id, @Valid @RequestBody ForumRequest request) {
        ForumResponse forum = forumService.updateForum(id, request);
        if (forum == null) throw new ResourceNotFoundException("Forum niet gevonden: " + id);
        return ResponseEntity.ok(forum);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ForumResponse> deleteForum(@PathVariable String id) {
        ForumResponse forum = forumService.deleteForum(id);
        if (forum == null) throw new ResourceNotFoundException("Forum niet gevonden: " + id);
        return ResponseEntity.ok(forum);
    }
}
