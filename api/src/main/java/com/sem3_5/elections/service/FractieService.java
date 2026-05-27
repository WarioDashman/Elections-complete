package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.FractieResponse;

import java.util.List;

public interface FractieService {
    List<FractieResponse> getActiveFracties();
}
