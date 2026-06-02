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

/**
 * Unit tests for {@link ConstituencyServiceImpl}.
 *
 * Verifies service behaviour in seperation from the database by mocking the repository layer.
 */
@ExtendWith(MockitoExtension.class)
class ConstituencyServiceTest {

    @Mock
    private ConstituencyRepository repository;

    @InjectMocks
    private ConstituencyServiceImpl service;

    /**
     * Retrieves all constituencies from the repository.
     */
    @Test
    void shouldReturnAllConstituencies() {

        when(repository.findAll()).thenReturn(List.of(
                new Constituency(),
                new Constituency()
        ));

        List<Constituency> result = service.getAllConstituencies();

        assertEquals(2, result.size());
        verify(repository, times(1)).findAll();
    }

    /**
     * Returns a constituency when the ID exists.
     */
    @Test
    void shouldReturnConstituencyById() {

        Constituency c = new Constituency();
        c.setId(1L);
        c.setName("Amsterdam");

        when(repository.findById(1L)).thenReturn(Optional.of(c));

        Constituency result = service.getConstituencyById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Amsterdam", result.getName());

        verify(repository, times(1)).findById(1L);
    }

    /**
     * Returns null when no constituency is found.
     */
    @Test
    void shouldReturnNullWhenNotFound() {

        when(repository.findById(1L)).thenReturn(Optional.empty());

        Constituency result = service.getConstituencyById(1L);

        assertNull(result);

        verify(repository, times(1)).findById(1L);
    }

    /**
     * Returns constituencies filtered by election ID.
     */
    @Test
    void shouldReturnConstituenciesByElectionId() {

        Constituency c = new Constituency();
        c.setId(1L);
        c.setName("Amsterdam");
        c.setElectionId("TK2023");

        when(repository.findByElectionId("TK2023"))
                .thenReturn(List.of(c));

        List<Constituency> result = service.getByElectionId("TK2023");

        assertEquals(1, result.size());
        assertEquals("TK2023", result.get(0).getElectionId());
        assertEquals("Amsterdam", result.get(0).getName());

        verify(repository, times(1)).findByElectionId("TK2023");
    }

    /**
     * Returns an empty list when no data exists.
     */
    @Test
    void shouldReturnEmptyListWhenNoData() {

        when(repository.findAll()).thenReturn(List.of());

        List<Constituency> result = service.getAllConstituencies();

        assertTrue(result.isEmpty());

        verify(repository, times(1)).findAll();
    }

    /**
     * Returns an empty list when election ID has no results.
     */
    @Test
    void shouldReturnEmptyWhenElectionNotFound() {

        when(repository.findByElectionId("UNKNOWN"))
                .thenReturn(List.of());

        List<Constituency> result = service.getByElectionId("UNKNOWN");

        assertTrue(result.isEmpty());

        verify(repository, times(1)).findByElectionId("UNKNOWN");
    }

    /**
     * Verifies repository is called exactly once.
     */
    @Test
    void shouldCallRepositoryOnce() {

        when(repository.findAll()).thenReturn(List.of());

        service.getAllConstituencies();

        verify(repository, times(1)).findAll();
    }
}