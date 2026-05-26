package com.sem3_5.elections.service;

import java.util.List;
import java.util.Optional;

import com.sem3_5.elections.model.Candidate;
import com.sem3_5.elections.model.Constituency;

public interface IConstituencyService {

    List<Constituency> getAllConstituencies();

    List<Constituency> getByElectionId(String electionId);

    Constituency getConstituencyById(Long constituencyId);
}
