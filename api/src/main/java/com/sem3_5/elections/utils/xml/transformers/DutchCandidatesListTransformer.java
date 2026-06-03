package com.sem3_5.elections.utils.xml.transformers;

import com.sem3_5.elections.model.Candidate;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.repository.CandidateRepository;
import com.sem3_5.elections.repository.PartyRepository;
import com.sem3_5.elections.utils.xml.CandidatesListTransformer;
import com.sem3_5.elections.utils.xml.TagAndAttributeNames;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Transforms candidate list data into the appropriate model classes.
 * Handles party and candidate registration from the Kandidatenlijsten XML files,
 * including storing the candidate's ShortCode for later vote lookups.
 */
public class DutchCandidatesListTransformer implements CandidatesListTransformer, TagAndAttributeNames {
    private static final Logger log = LoggerFactory.getLogger(DutchCandidatesListTransformer.class);
    private final Election election;
    private final CandidateRepository candidateRepository;
    private final PartyRepository partyRepository;
    private Party currentParty;
    private final List<Candidate> pendingCandidates = new ArrayList<>();
    // Parallel list tracking the in-memory Party for each pending candidate,
    // so flush() doesn't need to call c.getParty() on the returned (lazy-proxy) entities.
    private final List<Party> pendingCandidateParties = new ArrayList<>();


    /**
     * Creates a new transformer for handling the candidate lists. It expects an instance of Election that can
     * be used for storing the candidates lists.
     * @param election the election in which the candidate lists wil be stored.
     * @param candidateRepository the repository used to persist candidate data.
     * @param partyRepository the repository used to update party data (e.g. affiliationId).
     */
    public DutchCandidatesListTransformer(Election election, CandidateRepository candidateRepository, PartyRepository partyRepository) {
        this.election = election;
        this.candidateRepository = candidateRepository;
        this.partyRepository = partyRepository;
    }

    @Override
    public void registerParty(Map<String, String> electionData) {
        String partyName = electionData.get(REGISTERED_NAME);
        String affiliationIdStr = electionData.get(AFFILIATION_IDENTIFIER_ID);

        if (partyName == null) {
            log.warn("Skipping affiliation with empty RegisteredName (Id={})", affiliationIdStr);
            currentParty = null;
            return;
        }

        currentParty = election.getParties().stream()
                .filter(p -> partyName.equals(p.getName()))
                .findFirst()
                .orElse(null);

        if (currentParty == null) {
            log.warn("Party not found in election, creating new entry: {}", partyName);
            currentParty = new Party();
            currentParty.setName(partyName);
            currentParty.setElection(election);
            if (affiliationIdStr != null) {
                currentParty.setAffiliationId(parseLongOrNull(affiliationIdStr));
            }
            currentParty = partyRepository.save(currentParty);
            election.getParties().add(currentParty);
            return;
        }

        // Party already in memory — populate its candidates from DB if not yet done,
        // so the duplicate-check in registerCandidate works correctly on restart.
        if (currentParty.getCandidates().isEmpty()) {
            List<com.sem3_5.elections.model.Candidate> existing = candidateRepository.findByPartyId(currentParty.getId());
            existing.forEach(currentParty.getCandidates()::add);
        }

        if (affiliationIdStr != null) {
            Long affiliationId = parseLongOrNull(affiliationIdStr);
            if (!affiliationId.equals(currentParty.getAffiliationId())) {
                currentParty.setAffiliationId(affiliationId);
                partyRepository.save(currentParty);
            }
        }
    }

    @Override
    public void registerCandidate(Map<String, String> electionData) {
        if (currentParty == null) return;

        Long candidateId = parseLongOrNull(electionData.get(CANDIDATE_IDENTIFIER_ID));
        String gender = electionData.get(GENDER);


        // Skip if this candidate was already saved from a duplicate file
        boolean alreadyExists = currentParty.getCandidates().stream()
                .anyMatch(c -> candidateId.equals(c.getListPosition()));
        if (alreadyExists) return;

        Candidate candidate = new Candidate();
        candidate.setElection(election);
        candidate.setParty(currentParty);
        candidate.setListPosition(candidateId); // position on the party list, e.g. 1
        candidate.setInitials(electionData.get(NAME_LINE));          // e.g. "D." or "S.T.M."
        candidate.setFirstName(electionData.get(FIRST_NAME));
        candidate.setNamePrefix(electionData.get(NAME_PREFIX));      // e.g. "van", "de", "van der"
        candidate.setLastName(electionData.get(LAST_NAME));
        candidate.setGender(gender != null ? gender : "male");        // only "female" is explicitly stated in the XML
        candidate.setLocality(electionData.get(LOCALITY_NAME));      // qualifying address city
        candidate.setShortCode(electionData.get(CANDIDATE_IDENTIFIER_SHORT_CODE));

        pendingCandidates.add(candidate);
        pendingCandidateParties.add(currentParty);
    }

    @Override
    public void flush() {
        if (!pendingCandidates.isEmpty()) {
            List<Candidate> saved = candidateRepository.saveAll(pendingCandidates);
            for (int i = 0; i < saved.size(); i++) {
                pendingCandidateParties.get(i).getCandidates().add(saved.get(i));
            }
            pendingCandidates.clear();
            pendingCandidateParties.clear();
        }
    }

    private Long parseLongOrNull(String value) {
        if (value == null) return null;
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}


