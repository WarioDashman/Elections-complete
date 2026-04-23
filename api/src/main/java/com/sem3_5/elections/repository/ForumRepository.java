package com.sem3_5.elections.repository;

import org.springframework.stereotype.Repository;

import com.sem3_5.elections.model.Forum;

import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class ForumRepository extends EntityRepository<Forum> {
    public ForumRepository() {
        super(Forum.class);
    }

    // Forum uses Long as its id type, so we parse the String path variable to Long
    @Override
    public Forum findById(String id) {
        return entityManager.find(Forum.class, Long.valueOf(id));
    }
}
