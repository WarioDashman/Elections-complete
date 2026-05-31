package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.ChesPartyResponse;

import java.util.List;

/**
 * Service interface defining CHES data business operations.
 */
public interface ChesService {

    /**
     * Returns CHES 2024 data for all Dutch parties.
     *
     * @return list of CHES party responses for the Netherlands
     */
    List<ChesPartyResponse> getNlParties();
}
