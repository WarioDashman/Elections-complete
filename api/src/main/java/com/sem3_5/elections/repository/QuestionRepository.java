package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.Question;
import org.springframework.stereotype.Repository;

/**
 * Repository for Question persistence, providing JPQL query methods.
 */
/**
 * Repository for Question persistence, providing JPQL query methods.
 */
@Repository
public class QuestionRepository extends EntityRepository<Question> {
    public QuestionRepository() {
        super(Question.class);
    }
}
