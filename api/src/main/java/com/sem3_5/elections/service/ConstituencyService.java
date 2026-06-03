package com.sem3_5.elections.service;

import java.util.List;
import com.sem3_5.elections.model.Constituency;
import org.springframework.data.domain.Pageable;

/**
 * Service interface defining constituency business operations.
 */
public interface ConstituencyService {

    /**
     * Returns all constituencies in the database.
     *
     * @return list of all constituencies
     */
    List<Constituency> getAllConstituencies();

    /**
     * Returns all constituencies for the given election.
     *
     * @param electionId the election identifier
     * @return list of constituencies in that election
     */
    List<Constituency> getByElectionId(String electionId, Pageable pageable);

    /**
     * Returns the constituency with the given database ID, or {@code null} if not found.
     *
     * @param constituencyId the constituency's database ID
     * @return matching constituency, or {@code null}
     */
    Constituency getConstituencyById(Long constituencyId);
}
