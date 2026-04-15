package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.Candidate;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@Transactional
public class CandidateRepository extends EntityRepository<Candidate> {

    public CandidateRepository() {super(Candidate.class);}

    public Optional<Candidate> findByName(String name){
        return entityManager.createQuery(
                "SELECT c FROM Candidate c WHERE c.firstName = :name OR c.lastName = :name",
                Candidate.class)
                .setParameter("name", name)
                .getResultList().stream().findFirst();


    }
}
