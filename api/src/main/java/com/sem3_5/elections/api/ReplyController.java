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

import com.sem3_5.elections.dto.ReplyRequest;
import com.sem3_5.elections.dto.ReplyResponse;
import com.sem3_5.elections.exceptions.ResourceNotFoundException;
import com.sem3_5.elections.service.IReplyService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/replies")
@RequiredArgsConstructor
public class ReplyController {
    private final IReplyService replyService;

    @GetMapping("/form/{forumId}")
    public ResponseEntity<List<ReplyResponse>> getRepliesByForumId(@PathVariable String forumId) {
        return ResponseEntity.ok(replyService.getAllRepliesByForumId(forumId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReplyResponse> getReplyById(@PathVariable String id) {
        ReplyResponse reply = replyService.getReplyById(id);
        if (reply == null) throw new ResourceNotFoundException("Reactie niet gevonden: " + id);
        return ResponseEntity.ok(reply);
    }

    @PostMapping
    public ResponseEntity<ReplyResponse> createReply(@Valid @RequestBody ReplyRequest request) {
        ReplyResponse reply = replyService.createReply(request);
        if (reply == null) throw new ResourceNotFoundException("Forum niet gevonden: " + request.getForumId());
        return ResponseEntity.status(201).body(reply);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReplyResponse> updateReply(@PathVariable String id, @Valid @RequestBody ReplyRequest request) {
        ReplyResponse reply = replyService.updateReply(id, request);
        if (reply == null) throw new ResourceNotFoundException("Reactie niet gevonden: " + id);
        return ResponseEntity.ok(reply);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ReplyResponse> deleteReply(@PathVariable String id) {
        ReplyResponse reply = replyService.deleteReply(id);
        if (reply == null) throw new ResourceNotFoundException("Reactie niet gevonden: " + id);
        return ResponseEntity.ok(reply);
    }
}
