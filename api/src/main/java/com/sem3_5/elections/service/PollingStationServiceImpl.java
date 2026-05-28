package com.sem3_5.elections.service;

import com.sem3_5.elections.model.PollingStation;
import com.sem3_5.elections.repository.PollingStationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of {@link PollingStationService} providing polling station business logic.
 */
/**
 * Implementation of {@link PollingStationService} providing PollingStation business logic.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PollingStationServiceImpl implements PollingStationService {
    private final PollingStationRepository pollingStationRepository;

    @Override
    public List<PollingStation> getAllPollingStations() {
        return pollingStationRepository.findAll();
    }

    @Override
    public PollingStation getPollingStationById(String id) {
        return pollingStationRepository.findByStationId(id);
    }
}
