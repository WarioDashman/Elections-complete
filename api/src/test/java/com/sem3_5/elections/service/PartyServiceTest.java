package com.sem3_5.elections.service;

import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.repository.PartyRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PartyServiceTest {

    @Mock
    private DutchElectionService electionService;

    @Mock
    private PartyRepository partyRepository;

    @InjectMocks
    private PartyService partyService;

    @Test
    void shouldReturnAllPartiesForElection() {

        Party party = new Party();
        party.setName("D66");

        Election election = new Election();
        election.addParty(party);

        when(electionService.getElection("2025"))
                .thenReturn(election);

        List<Party> result =
                partyService.getAllParties("2025");

        assertEquals(1, result.size());
        assertEquals("D66", result.get(0).getName());
    }

    @Test
    void shouldReturnEmptyListWhenElectionNotFound() {

        when(electionService.getElection("2025"))
                .thenReturn(null);

        List<Party> result =
                partyService.getAllParties("2025");

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnPartyById() {

        Party party = new Party();
        party.setName("D66");
        party.setElectionId("2025");

        when(partyRepository.findByElectionIdAndName("2025", "D66"))
                .thenReturn(Optional.of(party));

        Optional<Party> result =
                partyService.getPartyById("2025", "D66");

        assertTrue(result.isPresent());
        assertEquals("D66", result.get().getName());
    }

    @Test
    void shouldReturnEmptyWhenPartyNotFound() {

        when(partyRepository.findByElectionIdAndName("2026", "PVDA"))
                .thenReturn(Optional.empty());

        Optional<Party> result =
                partyService.getPartyById("2026", "PVDA");

        assertTrue(result.isEmpty());
    }
}