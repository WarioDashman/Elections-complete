package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.Candidate;

import java.util.Optional;

public class CandidateRepository extends EntityRepository<Candidate> {

    public CandidateRepository() {super(Candidate.class);}

    public Optional<Candidate> findByName(String name){
        return entityManager.createQuery(
                "SELECT C FROM C Candidate c WHERE c.candidateId = :name",
                Candidate.class)
                .setParameter("name", name)
                .getResultList().stream().findFirst();


    }
}
