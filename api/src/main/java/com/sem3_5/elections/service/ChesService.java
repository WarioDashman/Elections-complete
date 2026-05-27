package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.ChesPartyResponse;

import java.util.List;

/**
 * Service interface defining CHES data business operations.
 */
public interface ChesService {
    List<ChesPartyResponse> getNlParties();
}
