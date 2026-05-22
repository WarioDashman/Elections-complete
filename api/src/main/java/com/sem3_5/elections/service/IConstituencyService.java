package com.sem3_5.elections.service;

import java.util.List;
import java.util.Optional;

import com.sem3_5.elections.model.Constituency;

public interface IConstituencyService {

    List<Constituency> getAllConstituencies();

    Constituency getById(Long id);

    List<Constituency> getByElectionId(String electionId);
}
