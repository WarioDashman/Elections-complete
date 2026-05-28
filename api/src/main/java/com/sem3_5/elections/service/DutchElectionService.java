package com.sem3_5.elections.service;

import com.sem3_5.elections.model.Election;

import java.util.Collection;

/**
 * Service interface defining Dutch election data operations.
 */
public interface DutchElectionService {
    Collection<Election> getElections();
    Election getElection(String electionId);
    boolean electionExists(String electionId);
    Election readResults(String electionId, String folderName);
}
