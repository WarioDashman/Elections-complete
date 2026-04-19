package com.sem3_5.elections.utils.xml.transformers;

import com.sem3_5.elections.model.Candidate;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.repository.CandidateRepository;
import com.sem3_5.elections.utils.xml.CandidatesListTransformer;
import com.sem3_5.elections.utils.xml.TagAndAttributeNames;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * Transforms candidate list data into the appropriate model classes.
 * Handles party and candidate registration from the Kandidatenlijsten XML files,
 * including storing the candidate's ShortCode for later vote lookups.
 */
public class DutchCandidatesListTransformer implements CandidatesListTransformer, TagAndAttributeNames {
    private final Election election;
    private final CandidateRepository candidateRepository;
    private Party currentParty;


    /**
     * Creates a new transformer for handling the candidate lists. It expects an instance of Election that can
     * be used for storing the candidates lists.
     * @param election the election in which the candidate lists wil be stored.
     */
    public DutchCandidatesListTransformer(Election election, CandidateRepository candidateRepository) {
        this.election = election;
        this.candidateRepository = candidateRepository;
    }

    @Override
    public void registerParty(Map<String, String> electionData) {

        String partyName = electionData.get(REGISTERED_NAME);

        try {
            currentParty = election.getParty(partyName);
        } catch (NoSuchElementException e) {
            currentParty = new Party();
            currentParty.setId(partyName);
            currentParty.setName(partyName);
            currentParty.setElectionId(election.getId());

            election.addParty(currentParty);
        }




    }

    @Override
    public void registerCandidate(Map<String, String> electionData) {
        if (currentParty == null) return;

        String firstName = electionData.get(FIRST_NAME);
        String lastName = electionData.get(LAST_NAME);
        String candidateIdStr = electionData.get(CANDIDATE_IDENTIFIER_ID);

        if (candidateIdStr == null) return;

        String shortCode = electionData.get(CANDIDATE_IDENTIFIER_SHORT_CODE);
        Long candidateId;
        try {
            candidateId = Long.parseLong(candidateIdStr);
        } catch (NumberFormatException e) {
            // Ignore malformed ids so one bad row does not block the full import.
            return;
        }

        Optional<Candidate> existing = candidateRepository.findByPartyIdAndId(currentParty.getId(), candidateId);
        Candidate candidate;
        if (existing.isPresent()) {
            candidate = existing.get();
        } else {
            candidate = new Candidate(null, candidateId, currentParty.getId(), firstName, lastName, false, 0, shortCode, 0);
            candidateRepository.save(candidate);
        }

        currentParty.addCandidate(candidate);


    }
}


