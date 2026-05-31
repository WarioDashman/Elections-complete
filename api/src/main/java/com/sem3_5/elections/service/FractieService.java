package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.FractieResponse;

import java.util.List;

/**
 * Service interface defining fractie retrieval operations.
 */
public interface FractieService {

    /**
     * Returns all currently active party groups (fracties) with their live seat counts.
     *
     * @return list of active fracties
     */
    List<FractieResponse> getActiveFracties();
}
