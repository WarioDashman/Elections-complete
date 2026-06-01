package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.GeoJsonFeature;
import com.sem3_5.elections.dto.GeoJsonResponse;
import com.sem3_5.elections.model.Constituency;
import com.sem3_5.elections.repository.ConstituencyRepository;
import com.sem3_5.elections.service.MapServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MapServiceTest {

    @Mock
    private ConstituencyRepository constituencyRepository;

    @InjectMocks
    private MapServiceImpl mapService;

    @Test
    void shouldCreateGeoJsonResponseFromConstituencies() {

        Constituency constituency = new Constituency();
        constituency.setId(1L);
        constituency.setName("Amsterdam");
        constituency.setCast(1000L);
        constituency.setTotalCounted(950L);
        constituency.setInvalidVotes(20L);
        constituency.setBlankVotes(30L);

        when(constituencyRepository.findAll())
                .thenReturn(List.of(constituency));

        GeoJsonResponse result = mapService.getConstituencyMap();

        assertNotNull(result);
        assertEquals("FeatureCollection", result.getType());
        assertNotNull(result.getFeatures());

        verify(constituencyRepository).findAll();
    }

    @Test
    void shouldReturnFeatureForConstituency() {

        Constituency c = new Constituency();
        c.setId(1L);
        c.setName("Velsen");

        when(constituencyRepository.findAll())
                .thenReturn(List.of(c));

        GeoJsonResponse result = mapService.getConstituencyMap();

        assertFalse(result.getFeatures().isEmpty());
    }

    @Test
    void shouldReturnEmptyFeatureCollectionWhenNoConstituencies() {

        when(constituencyRepository.findAll())
                .thenReturn(List.of());

        GeoJsonResponse result = mapService.getConstituencyMap();

        assertTrue(result.getFeatures().isEmpty());
    }
}