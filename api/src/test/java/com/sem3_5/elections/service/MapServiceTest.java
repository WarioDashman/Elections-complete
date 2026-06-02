package com.sem3_5.elections.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sem3_5.elections.model.Constituency;
import com.sem3_5.elections.repository.ConstituencyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link MapServiceImpl}.
 *
 * Verifies GeoJSON transformation logic based on constituency input data.
 * Repository is mocked to isolate service behaviour.
 * ObjectMapper is a real instance (@Spy) because MapServiceImpl uses it
 * to parse the GeoJSON classpath resource — it cannot be fully mocked.
 */
@ExtendWith(MockitoExtension.class)
class MapServiceTest {

    @Mock
    private ConstituencyRepository constituencyRepository;

    // Real ObjectMapper needed: MapServiceImpl uses it to parse the GeoJSON file.
    // Without this, the objectMapper field is null and loadGeoJson() throws NPE.
    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private MapServiceImpl mapService;

    /**
     * Returns a valid GeoJSON FeatureCollection when constituencies exist.
     * Features may be empty when constituencies have no matching municipalities
     * in the GeoJSON file, but the response structure must always be valid.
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
        // No municipalities set → mergeGeometries returns null → feature is filtered out.
        // The response is still a valid FeatureCollection, just with 0 features.
        c.setMunicipalities(List.of());

        when(constituencyRepository.findAll()).thenReturn(List.of(c));

        var result = mapService.getConstituencyMap();

        assertNotNull(result);
        assertEquals("FeatureCollection", result.getType());
        assertNotNull(result.getFeatures());

        verify(constituencyRepository, times(1)).findAll();
    }

    /**
     * Returns a valid FeatureCollection structure when a constituency exists,
     * even if no GeoJSON geometry can be matched (no municipalities set).
     */
    @Test
    void shouldReturnValidFeatureCollectionStructureForConstituency() {

        Constituency c = new Constituency();
        c.setId(1L);
        c.setName("Velsen");
        c.setMunicipalities(List.of());

        when(constituencyRepository.findAll()).thenReturn(List.of(c));

        var result = mapService.getConstituencyMap();

        assertNotNull(result);
        assertEquals("FeatureCollection", result.getType());
        assertNotNull(result.getFeatures());
    }

    /**
     * Returns an empty FeatureCollection when no constituencies exist.
     */
    @Test
    void shouldReturnEmptyFeatureCollectionWhenNoConstituencies() {

        when(constituencyRepository.findAll()).thenReturn(List.of());

        var result = mapService.getConstituencyMap();

        assertNotNull(result);
        assertEquals("FeatureCollection", result.getType());
        assertTrue(result.getFeatures().isEmpty());

        verify(constituencyRepository, times(1)).findAll();
    }
}
