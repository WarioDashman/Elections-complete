package com.sem3_5.elections.service;

import com.sem3_5.elections.model.*;
import com.sem3_5.elections.repository.CandidateRepository;
import com.sem3_5.elections.repository.ConstituencyRepository;
import com.sem3_5.elections.repository.MunicipalityRepository;
import com.sem3_5.elections.utils.PathUtils;
import com.sem3_5.elections.utils.xml.*;
import com.sem3_5.elections.utils.xml.transformers.*;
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
    private final Map<String, Election> elections = new HashMap<>();
    private final MunicipalityRepository municipalityRepository;
    private final ConstituencyRepository constituencyRepository;
    private final CandidateRepository candidateRepository;

    public DutchElectionService(MunicipalityRepository municipalityRepository, ConstituencyRepository constituencyRepository, CandidateRepository candidateRepository) {
        this.municipalityRepository = municipalityRepository;
        this.constituencyRepository = constituencyRepository;
        this.candidateRepository = candidateRepository;
    }

    public Collection<Election> getElections() {
        return elections.values();
    }
    

    public Election getElection(String electionId) {
        return elections.get(electionId);
    }

    public Election readResults(String electionId, String folderName) {
        // If we already have the results, there is no need to process the files
        Election election = getElection(electionId);
        if (election != null) {
            return election;
        }

        election = new Election(electionId);
        DutchElectionParser electionParser = new DutchElectionParser(
                new DutchDefinitionTransformer(election, constituencyRepository),
                new DutchCandidatesListTransformer(election, candidateRepository    ),
                new DutchResultTransformer(election),
                new DutchNationalVotesTransformer(election),
                new DutchConstituencyVotesTransformer(election, constituencyRepository),
                new DutchMunicipalityVotesTransformer(election, municipalityRepository, constituencyRepository)
        );

        try {
            // Assuming the election data is somewhere on the class-path it should be found.
            // Please note that you can also specify an absolute path to the folder!
            electionParser.parseResults(electionId, PathUtils.getResourcePath("/%s".formatted(folderName)));
            // Do whatever you like to do
            System.out.println("Dutch Election results: " + election);
            // Store the results for later usage, and this would also be a good time
            // to send the election information to a database for example.
            elections.put(electionId, election);

            return election;
        } catch (IOException | XMLStreamException | NullPointerException | ParserConfigurationException | SAXException e) {
            System.err.println("Failed to process the election results!");
            e.printStackTrace();
            throw new RuntimeException("Failed to process election results", e);
        }
    }

}
