package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.DebateResponse;

import java.util.List;

/**
 * Service interface defining debate retrieval operations.
 */
public interface DebateService {

    /**
     * Returns a list of upcoming Tweede Kamer debates from the live OData API.
     *
     * @return list of upcoming debate responses
     */
    List<DebateResponse> getUpcomingDebates();
}
