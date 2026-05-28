package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.DebateResponse;

import java.util.List;

/**
 * Service interface defining debate retrieval operations.
 */
public interface DebateService {
    List<DebateResponse> getUpcomingDebates();
}
