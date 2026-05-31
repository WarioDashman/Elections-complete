package com.sem3_5.elections.service;

import com.sem3_5.elections.model.Election;

import java.util.Collection;

/**
 * Service interface defining Dutch election data operations.
 */
public interface DutchElectionService {

    /**
     * Returns all elections currently stored in the system.
     *
     * @return collection of all elections
     */
    Collection<Election> getElections();

    /**
     * Returns the election with the given identifier, or {@code null} if not found.
     *
     * @param electionId the election identifier (e.g. "TK2023")
     * @return matching election, or {@code null}
     */
    Election getElection(String electionId);

    /**
     * Returns {@code true} if an election with the given identifier exists.
     *
     * @param electionId the election identifier
     * @return {@code true} if the election is present
     */
    boolean electionExists(String electionId);

    /**
     * Reads and parses election results from the XML files in the given folder,
     * then stores the results in the database.
     *
     * @param electionId the election identifier
     * @param folderName the name of the folder containing the XML result files
     * @return the parsed election, or {@code null} if parsing failed
     */
    Election readResults(String electionId, String folderName);
}
