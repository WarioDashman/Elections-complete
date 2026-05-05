package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.Candidate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@Transactional
public class CandidateRepository extends EntityRepository<Candidate> {

    public CandidateRepository() {super(Candidate.class);}

    public Optional<Candidate> findByName(String name) {
        return entityManager.createQuery(
                        "SELECT c FROM Candidate c WHERE c.firstName = :name OR c.lastName = :name",
                        Candidate.class)
                .setParameter("name", name)
                .getResultStream().findFirst();
    }

    public Optional<Candidate> findById(Long id){
        return Optional.ofNullable(entityManager.find(Candidate.class, id));
    }

    public Optional<Candidate> findByPartyIdAndName(String partyId, String firstName, String lastName){
        return entityManager.createQuery(
                        "SELECT c FROM Candidate c WHERE c.partyId = :partyId AND c.firstName = :firstName AND c.lastName = :lastName",
                        Candidate.class)
                .setParameter("partyId", partyId)
                .setParameter("firstName", firstName)
                .setParameter("lastName", lastName)
                .getResultStream().findFirst();
    }

    public Optional<Candidate> findByPartyIdAndId(String partyId, Long id){
        return entityManager.createQuery(
                        "SELECT c FROM Candidate c WHERE c.partyId = :partyId AND c.id = :id",
                        Candidate.class)
                .setParameter("partyId", partyId)
                .setParameter("id", id)
                .getResultStream().findFirst();
    }

    public Candidate save(Candidate candidate){
        entityManager.persist(candidate);
        return candidate;
    }
}
