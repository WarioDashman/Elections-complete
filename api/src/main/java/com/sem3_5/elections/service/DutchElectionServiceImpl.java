package com.sem3_5.elections.service;

import com.sem3_5.elections.model.*;
import com.sem3_5.elections.repository.*;
import com.sem3_5.elections.utils.PathUtils;
import com.sem3_5.elections.utils.xml.*;
import com.sem3_5.elections.utils.xml.transformers.*;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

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
 * Implementation of {@link DutchElectionService} providing Dutch election parsing and persistence logic.
 */
/**
 * Implementation of {@link DutchElectionService} providing DutchElection business logic.
 */
@Service
@RequiredArgsConstructor
public class DutchElectionServiceImpl implements DutchElectionService {
    private static final Logger log = LoggerFactory.getLogger(DutchElectionServiceImpl.class);
    private final Map<String, Election> elections = new HashMap<>();
    private final MunicipalityRepository municipalityRepository;
    private final ConstituencyRepository constituencyRepository;
    private final ElectionRepository electionRepository;
    private final CandidateRepository candidateRepository;
    private final PartyRepository partyRepository;
    private final VotesRepository votesRepository;
    private final PollingStationRepository pollingStationRepository;

    @PostConstruct
    @Transactional
    public void init() {
        for (String year : new String[]{"TK2017", "TK2021", "TK2023", "TK2025"}) {
            try {
                readResults(year, year);
            } catch (Exception e) {
                log.warn("Failed to load {} during initialization: {}", year, e.getMessage());
            }
        }
    }

    public Collection<Election> getElections() {
        return elections.values();
    }
    

    public Election getElection(String electionId) {
        return elections.get(electionId);
    }

    public boolean electionExists(String electionId) {
        return elections.containsKey(electionId) || candidateRepository.existsByElectionId(electionId);
    }

    public Election readResults(String electionId, String folderName) {
        Election election = getElection(electionId);
        if (election != null) {
            return election;
        }

        if (candidateRepository.existsByElectionId(electionId)) {
            Election loaded = electionRepository.findById(electionId);
            if (loaded != null) {
                partyRepository.findByElectionId(electionId).forEach(p -> loaded.getParties().add(p));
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
                new DutchNationalVotesTransformer(election, candidateRepository, electionRepository, partyRepository),
                new DutchConstituencyVotesTransformer(election, constituencyRepository, votesRepository),
                new DutchMunicipalityVotesTransformer(election, municipalityRepository, constituencyRepository, pollingStationRepository, votesRepository)
        );

        try {
            electionParser.parseResults(electionId, PathUtils.getResourcePath("/%s".formatted(folderName)));
            log.info("Dutch Election results: {}", election);
            elections.put(electionId, election);

            return election;
        } catch (IOException | XMLStreamException | NullPointerException | ParserConfigurationException | SAXException e) {
            log.error("Failed to process the election results!", e);
            throw new RuntimeException("Failed to process election results", e);
        }
    }

}
