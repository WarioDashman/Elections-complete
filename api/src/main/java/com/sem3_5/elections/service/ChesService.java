package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.ChesPartyResponse;

import java.util.List;

public interface ChesService {
    List<ChesPartyResponse> getNlParties();
}
