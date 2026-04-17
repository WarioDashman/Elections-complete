package com.sem3_5.elections.api;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sem3_5.elections.model.Forum;
import com.sem3_5.elections.service.ForumService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("forums")
@RequiredArgsConstructor
public class ForumController {
    private final ForumService forumService;

    @GetMapping
    public List<Forum> getForums() {
        List<Forum> forums = forumService.getAllForums();
        return forums;
    }

    @GetMapping("/{id}")
    public Forum getForumById(@PathVariable String Id) {
        Forum forum = forumService.getForumById(Id);
        return forum;
    }

    @PostMapping
    public Forum createForum(@PathVariable String title, @PathVariable String description, @PathVariable String userName) {
        Forum forum = forumService.createForum(title, description, userName);
        return forum;
    }
}
