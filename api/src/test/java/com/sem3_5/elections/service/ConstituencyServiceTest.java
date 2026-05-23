package com.sem3_5.elections.service;

import com.sem3_5.elections.model.Constituency;
import com.sem3_5.elections.repository.ConstituencyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConstituencyServiceTest {

    @Mock
    private ConstituencyRepository constituencyRepository;

    @InjectMocks
    private ConstituencyService constituencyService;

    @Test
    void shouldReturnAllConstituencies() {
        Constituency c1 = new Constituency();
        c1.setId("C001");

        Constituency c2 = new Constituency();
        c2.setId("C002");

        when(constituencyRepository.findAll())
                .thenReturn(List.of(c1, c2));

        List<Constituency> result = constituencyService.getAllConstituencies();

        assertEquals(2, result.size());
        assertEquals("C001", result.get(0).getId());
        verify(constituencyRepository, times(1)).findAll();
    }

    @Test
    void shouldReturnConstituenciesByElectionId() {
        Constituency c1 = new Constituency();
        c1.setId("C001");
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
        c1.setId("C001");

        when(constituencyRepository.findById("C001"))
                .thenReturn(c1);

        Constituency result = constituencyService.getById("C001");

        assertNotNull(result);
        assertEquals("C001", result.getId());
        verify(constituencyRepository).findById("C001");
    }

    @Test
    void shouldReturnNullWhenConstituencyNotFound() {
        when(constituencyRepository.findById("UNKNOWN"))
                .thenReturn(null);

        Constituency result = constituencyService.getById("UNKNOWN");

        assertNull(result);
        verify(constituencyRepository).findById("UNKNOWN");
    }
}