package com.sem3_5.elections.service;

import java.util.List;
import com.sem3_5.elections.model.Constituency;

/**
 * Service interface defining constituency business operations.
 */
public interface ConstituencyService {

    List<Constituency> getAllConstituencies();

    List<Constituency> getByElectionId(String electionId);

    Constituency getConstituencyById(Long constituencyId);
}
