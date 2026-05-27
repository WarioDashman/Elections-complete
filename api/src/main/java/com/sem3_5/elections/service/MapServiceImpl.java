package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.GeoJsonFeature;
import com.sem3_5.elections.dto.GeoJsonResponse;
import com.sem3_5.elections.dto.MapProperties;
import com.sem3_5.elections.model.Constituency;
import com.sem3_5.elections.repository.ConstituencyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MapServiceImpl implements MapService {

    private static final Logger logger =
            LoggerFactory.getLogger(MapServiceImpl.class);

    private final ConstituencyRepository constituencyRepository;

    public GeoJsonResponse getConstituencyMap() {

        logger.info("Generating constituency GeoJSON map");

        List<Constituency> constituencies = constituencyRepository.findAll();

        logger.debug("Loaded {} constituencies from database",
                constituencies.size());


        List<GeoJsonFeature> features = new ArrayList<>();

        for (Constituency c : constituencies) {

            logger.debug("Processing constituency: {}", c.getName());

            Object geometry = loadGeometryFor(c.getName());

            if (geometry == null) {
                logger.warn("No geometry found for constituency: {}",
                        c.getName());
            }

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

        logger.info("Successfully generated GeoJSON with {} features",
                features.size());

        return GeoJsonResponse.builder()
                .type("FeatureCollection")
                .features(features)
                .build();
    }

    private Object loadGeometryFor(String name) {
        logger.debug("Loading geometry for constituency: {}", name);

        try {

            // TODO: implement real geometry loading

            return null;

        } catch (Exception e) {

            logger.error("Failed to load geometry for constituency: {}",
                    name, e);

            return null;
        }
    }
    }
}