package com.sem3_5.elections.service;

import com.sem3_5.elections.model.*;
import com.sem3_5.elections.repository.*;
import com.sem3_5.elections.utils.PathUtils;
import com.sem3_5.elections.utils.xml.*;
import com.sem3_5.elections.utils.xml.transformers.*;

import jakarta.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.stream.XMLStreamException;
import java.io.IOException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * A demo service for demonstrating how an EML-XML parser can be used inside a backend application.<br/>
 * The election information is stored based on the election id.
 * <br/>
 * <i><b>NOTE: </b>There are some TODO's and FIXME's present that need fixing!</i>
 */
@Service
public class DutchElectionService {
    private static final Logger log = LoggerFactory.getLogger(DutchElectionService.class);
    private final Map<String, Election> elections = new HashMap<>();
    private final MunicipalityRepository municipalityRepository;
    private final ConstituencyRepository constituencyRepository;
    private final ElectionRepository electionRepository;
    private final CandidateRepository candidateRepository;
    private final PartyRepository partyRepository;
    private final VotesRepository votesRepository;
    private final PollingStationRepository pollingStationRepository;

    public DutchElectionService(MunicipalityRepository municipalityRepository,
                                ConstituencyRepository constituencyRepository,
                                ElectionRepository electionRepository,
                                CandidateRepository candidateRepository,
                                PartyRepository partyRepository,
                                VotesRepository votesRepository,
                                PollingStationRepository pollingStationRepository) {
        this.municipalityRepository = municipalityRepository;
        this.constituencyRepository = constituencyRepository;
        this.electionRepository = electionRepository;
        this.candidateRepository = candidateRepository;
        this.partyRepository = partyRepository;
        this.votesRepository = votesRepository;
        this.pollingStationRepository = pollingStationRepository;
    }

    @PostConstruct
    public void init() {
        try {
            readResults("TK2023", "TK2023-Partial");
        } catch (Exception e) {
            log.warn("Failed to load election data during initialization: {}. " +
                    "Elections data will not be available until manually loaded or election data is found.",
                    e.getMessage());
        }
    }

    public Collection<Election> getElections() {
        return elections.values();
    }
    

    public Election getElection(String electionId) {
        return elections.get(electionId);
    }

    public Election readResults(String electionId, String folderName) {
        // If we already have the results in memory, there is no need to process the files
        Election election = getElection(electionId);
        if (election != null) {
            return election;
        }

        // If candidates already exist in the DB this election was fully imported before.
        // Reconstruct the in-memory election from the DB and skip all XML parsing.
        if (candidateRepository.existsByElectionId(electionId)) {
            Election loaded = electionRepository.findById(electionId);
            if (loaded != null) {
                partyRepository.findByElectionId(electionId).forEach(loaded::addParty);
                elections.put(electionId, loaded);
                log.info("Election {} already in database — skipping XML import", electionId);
                return loaded;
            }
        }

        election = new Election(electionId);
        DutchElectionParser electionParser = new DutchElectionParser(
                new DutchDefinitionTransformer(election, constituencyRepository, electionRepository, partyRepository),
                new DutchCandidatesListTransformer(election, candidateRepository, partyRepository),
                new DutchResultTransformer(election, partyRepository, candidateRepository),
                new DutchNationalVotesTransformer(election, candidateRepository, electionRepository),
                new DutchConstituencyVotesTransformer(election, constituencyRepository, votesRepository),
                new DutchMunicipalityVotesTransformer(election, municipalityRepository, constituencyRepository, pollingStationRepository, votesRepository)
        );

        try {
            // Assuming the election data is somewhere on the class-path it should be found.
            // Please note that you can also specify an absolute path to the folder!
            electionParser.parseResults(electionId, PathUtils.getResourcePath("/%s".formatted(folderName)));
            log.info("Dutch Election results: {}", election);
            // Store the results for later usage, and this would also be a good time
            // to send the election information to a database for example.
            elections.put(electionId, election);

            return election;
        } catch (IOException | XMLStreamException | NullPointerException | ParserConfigurationException | SAXException e) {
            log.error("Failed to process the election results!", e);
            throw new RuntimeException("Failed to process election results", e);
        }
    }

}
