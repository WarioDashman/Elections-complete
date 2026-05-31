package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.Report;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Repository for Report persistence, providing JPQL query methods.
 */
/**
 * Repository for Report persistence, providing JPQL query methods.
 */
@Repository
@Transactional
public class ReportRepository extends EntityRepository<Report> {

    public ReportRepository() {
        super(Report.class);
    }

    @Override
    public Report findById(String id) {
        return entityManager.find(Report.class, Long.valueOf(id));
    }
}
