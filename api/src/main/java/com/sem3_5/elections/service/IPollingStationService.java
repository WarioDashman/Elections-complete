package com.sem3_5.elections.service;

import com.sem3_5.elections.model.PollingStation;

import java.util.List;

public interface IPollingStationService {
    List<PollingStation> getAllPollingStations();
    PollingStation getPollingStationById(String id);
}
