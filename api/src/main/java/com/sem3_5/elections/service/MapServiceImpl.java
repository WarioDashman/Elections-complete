package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.GeoJsonFeature;
import com.sem3_5.elections.dto.GeoJsonResponse;
import com.sem3_5.elections.dto.MapProperties;
import com.sem3_5.elections.model.Constituency;
import com.sem3_5.elections.repository.ConstituencyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of {@link MapService} providing constituency GeoJSON map data.
 */
/**
 * Implementation of {@link MapService} providing Map business logic.
 */
@Service
@RequiredArgsConstructor
public class MapServiceImpl implements MapService {

    private final ConstituencyRepository constituencyRepository;

    public GeoJsonResponse getConstituencyMap() {

        List<Constituency> constituencies = constituencyRepository.findAll();
        List<GeoJsonFeature> features = new ArrayList<>();

        for (Constituency c : constituencies) {

            Object geometry = loadGeometryFor(c.getName());

            MapProperties props = MapProperties.builder()
                    .id(c.getId())
                    .name(c.getName())
                    .cast(c.getCast())
                    .totalCounted(c.getTotalCounted())
                    .invalidVotes(c.getInvalidVotes())
                    .blankVotes(c.getBlankVotes())
                    .build();

            GeoJsonFeature feature = GeoJsonFeature.builder()
                    .type("Feature")
                    .geometry(geometry)
                    .properties(props)
                    .build();

            features.add(feature);
        }

        return GeoJsonResponse.builder()
                .type("FeatureCollection")
                .features(features)
                .build();
    }

    private Object loadGeometryFor(String name) {
        return null;
    }
}