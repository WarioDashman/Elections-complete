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
import com.sem3_5.elections.exceptions.ResourceNotFoundException;
import com.sem3_5.elections.model.Forum;
import com.sem3_5.elections.service.IForumService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("forums")
@RequiredArgsConstructor
public class ForumController {
    private final IForumService forumService;

    @GetMapping
    public ResponseEntity<List<Forum>> getForums() {
        return ResponseEntity.ok(forumService.getAllForums());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Forum> getForumById(@PathVariable String id) {
        Forum forum = forumService.getForumById(id);

        if (forum == null) {
            throw new ResourceNotFoundException("Forum not found: " + id);
        }

        return ResponseEntity.ok(forum);
    }

    @PostMapping
    public ResponseEntity<Forum> createForum(@RequestBody ForumRequest request) {
        Forum forum = forumService.createForum(request);
        return ResponseEntity.status(201).body(forum);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Forum> updateForum(@PathVariable String id, @RequestBody ForumRequest request) {
        Forum forum = forumService.updateForum(id, request);

        if (forum == null) {
            throw new ResourceNotFoundException("Forum not found: " + id);
        }

        return ResponseEntity.ok(forum);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Forum> deleteForum(@PathVariable String id) {
        Forum forum = forumService.deleteForum(id);

        if (forum == null) {
            throw new ResourceNotFoundException("Forum not found: " + id);
        }

        return ResponseEntity.ok(forum);
    }
}
