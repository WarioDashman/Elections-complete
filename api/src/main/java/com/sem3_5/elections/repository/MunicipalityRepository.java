package com.sem3_5.elections.repository;

import org.springframework.stereotype.Repository;

import com.sem3_5.elections.model.Municipality;

import jakarta.transaction.Transactional;

@Repository
@Transactional
public class MunicipalityRepository extends EntityRepository<Municipality> {
    public MunicipalityRepository() {
        super(Municipality.class);
    }   
}
