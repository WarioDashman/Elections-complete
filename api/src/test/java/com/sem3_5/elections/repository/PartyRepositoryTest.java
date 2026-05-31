package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Party;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(PartyRepository.class)
class PartyRepositoryTest {

    @Autowired
    private PartyRepository partyRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldFindPartyByElectionIdAndName() {

        Election election = new Election("2025");
        entityManager.persist(election);

        Party party = new Party();
        party.setName("D66");
        party.setElection(election);

        entityManager.persist(party);
        entityManager.flush();

        Optional<Party> result =
                partyRepository.findByElectionIdAndName("2025", "D66");

        assertTrue(result.isPresent());
        assertEquals("D66", result.get().getName());
    }

    @Test
    void shouldReturnEmptyWhenPartyNotFound() {

        Election election = new Election("2025");
        entityManager.persist(election);

        Party party = new Party();
        party.setName("GroenLinks");
        party.setElection(election);

        entityManager.persist(party);
        entityManager.flush();

        Optional<Party> result =
                partyRepository.findByElectionIdAndName("2026", "PVDA");

        assertTrue(result.isEmpty());
    }
}