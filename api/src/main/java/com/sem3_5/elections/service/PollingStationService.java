package com.sem3_5.elections.service;

import com.sem3_5.elections.model.PollingStation;

import java.util.List;

/**
 * Service interface defining polling station business operations.
 */
public interface PollingStationService {

    /**
     * Returns all polling stations in the database.
     *
     * @return list of all polling stations
     */
    List<PollingStation> getAllPollingStations();

    /**
     * Returns the polling station with the given station identifier, or {@code null} if not found.
     *
     * @param id the station identifier
     * @return matching polling station, or {@code null}
     */
    PollingStation getPollingStationById(String id);
}
