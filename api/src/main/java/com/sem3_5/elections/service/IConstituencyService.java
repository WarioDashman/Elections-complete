package com.sem3_5.elections.service;

import java.util.List;
import java.util.Optional;

import com.sem3_5.elections.model.Constituency;

public interface IConstituencyService {

    List<Constituency> getConstituencies();

    List<Constituency> getAll();

    Constituency getById(Long id);

    List<Constituency> getByElectionId(String electionId);

    Optional<Constituency> getByElectionAndContest(String electionId, Long contestId);

}
