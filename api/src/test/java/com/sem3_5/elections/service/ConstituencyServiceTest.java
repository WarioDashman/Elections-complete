package com.sem3_5.elections.service;

import com.sem3_5.elections.model.Constituency;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.repository.ConstituencyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConstituencyServiceTest {

    @Mock
    private ConstituencyRepository repository;

    @InjectMocks
    private ConstituencyServiceImpl service;


    @Test
    void shouldReturnAllConstituencies() {

        when(repository.findAll()).thenReturn(List.of(
                new Constituency(),
                new Constituency()
        ));

        List<Constituency> result = service.getAllConstituencies();

        assertEquals(2, result.size());
        verify(repository).findAll();
    }

    @Test
    void shouldReturnConstituencyById() {

        Constituency c = new Constituency();
        c.setId(1L);

        when(repository.findById(1L)).thenReturn(Optional.of(c));

        Constituency result = service.getConstituencyById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void shouldReturnNullWhenNotFound() {

        when(repository.findById(1L)).thenReturn(Optional.empty());

        Constituency result = service.getConstituencyById(1L);

        assertNull(result);
    }

    @Test
    void shouldReturnConstituenciesByElectionId() {

        Election election = new Election("TK2023");

        Constituency c = new Constituency();
        c.setElection(election);

        when(repository.findByElectionId("TK2023"))
                .thenReturn(List.of(c));

        List<Constituency> result = service.getByElectionId("TK2023");

        assertEquals(1, result.size());
        assertEquals("TK2023", result.get(0).getElection().getId());
    }

    @Test
    void shouldReturnEmptyListWhenNoData() {

        when(repository.findAll()).thenReturn(List.of());

        List<Constituency> result = service.getAllConstituencies();

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyWhenElectionNotFound() {

        when(repository.findByElectionId("UNKNOWN"))
                .thenReturn(List.of());

        List<Constituency> result = service.getByElectionId("UNKNOWN");

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldCallRepositoryOnce() {

        when(repository.findAll()).thenReturn(List.of());

        service.getAllConstituencies();

        verify(repository, times(1)).findAll();
    }
}