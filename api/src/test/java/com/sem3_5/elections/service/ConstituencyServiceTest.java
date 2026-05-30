package com.sem3_5.elections.service;

import com.sem3_5.elections.model.Constituency;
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
    private ConstituencyRepository constituencyRepository;

    @InjectMocks
    private ConstituencyServiceImpl constituencyService;

    @Test
    void shouldReturnAllConstituencies() {
        Constituency c1 = new Constituency();
        c1.setId(1L);

        Constituency c2 = new Constituency();
        c2.setId(1L);

        when(constituencyRepository.findAll())
                .thenReturn(List.of(c1, c2));

        List<Constituency> result = constituencyService.getAllConstituencies();

        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).getId());
        verify(constituencyRepository, times(1)).findAll();
    }

    @Test
    void shouldReturnConstituenciesByElectionId() {
        Constituency c1 = new Constituency();
        c1.setId(1L);
        c1.setElectionId("TK2023");

        when(constituencyRepository.findByElectionId("TK2023"))
                .thenReturn(List.of(c1));

        List<Constituency> result =
                constituencyService.getByElectionId("TK2023");

        assertEquals(1, result.size());
        assertEquals("TK2023", result.get(0).getElectionId());
        verify(constituencyRepository).findByElectionId("TK2023");
    }

    @Test
    void shouldReturnConstituencyById() {
        Constituency c1 = new Constituency();
        c1.setId(1L);

        when(constituencyRepository.findById(1L))
                .thenReturn(Optional.of(c1));

        Constituency result = constituencyService.getConstituencyById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(constituencyRepository).findById(1L);
    }

    @Test
    void shouldReturnNullWhenConstituencyNotFound() {
        when(constituencyRepository.findById(1L))
                .thenReturn(Optional.empty());

        Constituency result = constituencyService.getConstituencyById(1L);

        assertNull(result);
        verify(constituencyRepository).findById(1L);
    }

    @Test
    void shouldReturnEmptyListWhenNoConstituenciesExist() {
        when(constituencyRepository.findAll())
                .thenReturn(List.of());

        List<Constituency> result =
                constituencyService.getAllConstituencies();

        assertTrue(result.isEmpty());
        verify(constituencyRepository).findAll();
    }

    @Test
    void shouldReturnEmptyListWhenElectionIdNotFound() {
        when(constituencyRepository.findByElectionId("UNKNOWN"))
                .thenReturn(List.of());

        List<Constituency> result =
                constituencyService.getByElectionId("UNKNOWN");

        assertTrue(result.isEmpty());
        verify(constituencyRepository).findByElectionId("UNKNOWN");
    }

    @Test
    void shouldReturnMultipleConstituenciesForElection() {

        Constituency c1 = new Constituency();
        c1.setElectionId("TK2023");

        Constituency c2 = new Constituency();
        c2.setElectionId("TK2023");

        when(constituencyRepository.findByElectionId("TK2023"))
                .thenReturn(List.of(c1, c2));

        List<Constituency> result =
                constituencyService.getByElectionId("TK2023");

        assertEquals(2, result.size());

        verify(constituencyRepository)
                .findByElectionId("TK2023");
    }
}