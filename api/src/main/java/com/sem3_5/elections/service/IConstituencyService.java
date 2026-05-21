package com.sem3_5.elections.service;

import java.util.List;
import java.util.Optional;

import com.sem3_5.elections.model.Constituency;

public interface IConstituencyService {

    List<Constituency> getAllConstituencies();

    Constituency getConstituencyById(String constituencyId);

    Optional<Constituency> getByElectionIdAndContestId(String electionId, Long contestId);

    List<Constituency> getConstituenciesByElectionId(String electionId);
}
