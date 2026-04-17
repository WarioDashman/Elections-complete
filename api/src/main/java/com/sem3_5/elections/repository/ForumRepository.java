package com.sem3_5.elections.repository;

import org.springframework.stereotype.Repository;

import com.sem3_5.elections.model.Forum;

import jakarta.transaction.Transactional;

@Repository
@Transactional
public class ForumRepository extends EntityRepository<Forum> {
    public ForumRepository() {
        super(Forum.class);
    }
}
