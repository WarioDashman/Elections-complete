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

/**
 * Unit tests for {@link MapServiceImpl}.
 *
 * Verifies GeoJSON transformation logic based on constituency input data.
 * Repository is mocked to isolate service behaviour.
 */
@ExtendWith(MockitoExtension.class)
class MapServiceTest {

    @Mock
    private ConstituencyRepository constituencyRepository;

    @InjectMocks
    private MapServiceImpl mapService;

    /**
     * Creates a valid GeoJSON FeatureCollection from constituency data.
     */
    @Test
    void shouldCreateGeoJsonResponseFromConstituencies() {

        Constituency c = new Constituency();
        c.setId(1L);
        c.setName("Amsterdam");
        c.setCast(1000L);
        c.setTotalCounted(950L);
        c.setInvalidVotes(20L);
        c.setBlankVotes(30L);

        when(constituencyRepository.findAll())
                .thenReturn(List.of(c));

        var result = mapService.getConstituencyMap();

        assertNotNull(result);
        assertEquals("FeatureCollection", result.getType());
        assertNotNull(result.getFeatures());
        assertEquals(1, result.getFeatures().size());

        verify(constituencyRepository, times(1)).findAll();
    }

    /**
     * Ensures at least one GeoJSON feature is created when data exists.
     */
    @Test
    void shouldReturnFeatureForConstituency() {

        Constituency c = new Constituency();
        c.setId(1L);
        c.setName("Velsen");

        when(constituencyRepository.findAll())
                .thenReturn(List.of(c));

        var result = mapService.getConstituencyMap();

        assertFalse(result.getFeatures().isEmpty());
        assertEquals("FeatureCollection", result.getType());
    }

    /**
     * Returns an empty FeatureCollection when no constituencies exist.
     */
    @Test
    void shouldReturnEmptyFeatureCollectionWhenNoConstituencies() {

        when(constituencyRepository.findAll())
                .thenReturn(List.of());

        var result = mapService.getConstituencyMap();

        assertNotNull(result);
        assertEquals("FeatureCollection", result.getType());
        assertTrue(result.getFeatures().isEmpty());

        verify(constituencyRepository, times(1)).findAll();
    }
}