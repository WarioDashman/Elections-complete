package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.DebateResponse;

import java.util.List;

public interface IDebateService {
    List<DebateResponse> getUpcomingDebates();
}
