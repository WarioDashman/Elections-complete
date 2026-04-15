package com.sem3_5.elections.utils.xml.transformers;

import com.sem3_5.elections.model.Candidate;
import com.sem3_5.elections.model.Constituency;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Municipality;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.model.Votes;
import com.sem3_5.elections.repository.ConstituencyRepository;
import com.sem3_5.elections.repository.MunicipalityRepository;
import com.sem3_5.elections.repository.VotesRepository;
import com.sem3_5.elections.utils.xml.TagAndAttributeNames;
import com.sem3_5.elections.utils.xml.VotesTransformer;

import java.util.HashSet;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * Transforms municipality-level vote data into the appropriate model classes.
 * Handles aggregated party votes per municipality and municipality metadata
 * (cast, counted, rejected votes) from the Telling_gemeente XML files.
 */
public class DutchMunicipalityVotesTransformer implements VotesTransformer, TagAndAttributeNames {
    private final Election election;
    private final MunicipalityRepository municipalityRepository;
    private final ConstituencyRepository constituencyRepository;
    private final VotesRepository votesRepository;
    private String currentMunicipalityName;
    private Party currentParty;
    private final Set<String> savedCandidateVoteKeys = new HashSet<>();

    /**
     * Creates a new transformer for handling the votes at the municipality level. It expects an instance of
     * Election that can be used for storing the results.
     * @param election the election in which the votes wil be stored.
     * @param municipalityRepository the repository used to persist municipality data.
     * @param constituencyRepository the repository used to look up constituency data.
     * @param votesRepository the repository used to persist vote records.
     */
    public DutchMunicipalityVotesTransformer(Election election, MunicipalityRepository municipalityRepository, ConstituencyRepository constituencyRepository, VotesRepository votesRepository) {
        this.election = election;
        this.municipalityRepository = municipalityRepository;
        this.constituencyRepository = constituencyRepository;
        this.votesRepository = votesRepository;
    }

    @Override
    public void registerPartyVotes(boolean aggregated, Map<String, String> electionData) {
        if (!aggregated || currentMunicipalityName == null) return;

        String partyName = electionData.get(REGISTERED_NAME);
        String votesStr = electionData.get(VALID_VOTES);
        if (partyName == null || votesStr == null) return;

        Integer voteCount = parseIntOrNull(votesStr);
        if (voteCount == null) return;

        // Check before adding so we can detect if this file is a duplicate
        boolean alreadyProcessed = election.getMunicipalityVotes()
                .getOrDefault(currentMunicipalityName, Map.of())
                .containsKey(partyName);

        election.addMunicipalityVotes(currentMunicipalityName, partyName, voteCount);

        try {
            Party party = election.getParty(partyName);
            currentParty = party;
            if (!alreadyProcessed) {
                Votes votes = new Votes();
                votes.setMunicipalityId(currentMunicipalityName);
                votes.setParty(party);
                votes.setValidVotes((long) voteCount);
                votesRepository.save(votes);
            }
        } catch (NoSuchElementException e) {
            currentParty = null;
        }
    }

    @Override
    public void registerCandidateVotes(boolean aggregated, Map<String, String> electionData) {
        if (!aggregated || currentMunicipalityName == null || currentParty == null) return;

        // Municipality XML uses CandidateIdentifier Id (list position), not ShortCode.
        String candidateIdStr = electionData.get(CANDIDATE_IDENTIFIER_ID);
        String votesStr = electionData.get(VALID_VOTES);

        if (candidateIdStr == null || votesStr == null) return;

        Integer listPosition = parseIntOrNull(candidateIdStr);
        if (listPosition == null) return;

        Candidate candidate = currentParty.getCandidateByListPosition(listPosition);
        if (candidate == null) return;

        Integer voteCount = parseIntOrNull(votesStr);
        if (voteCount == null) return;

        // Dedup: skip if this exact municipality+party+candidate combo was already saved
        String key = currentMunicipalityName + ":" + currentParty.getId() + ":" + listPosition;
        if (savedCandidateVoteKeys.contains(key)) return;
        savedCandidateVoteKeys.add(key);

        Votes votes = new Votes();
        votes.setMunicipalityId(currentMunicipalityName);
        votes.setParty(currentParty);
        votes.setCandidate(candidate);
        votes.setValidVotes((long) voteCount);
        votesRepository.save(votes);
    }

    @Override
    public void registerMetadata(boolean aggregated, Map<String, String> electionData) {
        if (!aggregated) return;

        String contestId = electionData.get(CONTEST_IDENTIFIER_ID);
        Constituency constituency = constituencyRepository
                .findByElectionIdAndContestId(election.getId(), contestId)
                .orElse(null);

        String municipalityName = electionData.get(AUTHORITY_IDENTIFIER);
        currentMunicipalityName = municipalityName;

        if (municipalityRepository.findByElectionIdAndName(election.getId(), municipalityName).isPresent()) {
            return;
        }

        Municipality municipality = new Municipality();
        municipality.setElectionId(election.getId());
        municipality.setConstituency(constituency);
        municipality.setName(municipalityName);
        municipality.setCast(parseIntOrNull(electionData.get(CAST)));
        municipality.setTotalCounted(parseIntOrNull(electionData.get(TOTAL_COUNTED)));
        municipality.setInvalidVotes(parseIntOrNull(electionData.get(REJECTED_VOTES_INVALID)));
        municipality.setBlankVotes(parseIntOrNull(electionData.get(REJECTED_VOTES_BLANCO)));

        municipalityRepository.save(municipality);
    }

    private Integer parseIntOrNull(String value) {
        if (value == null) return null;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
