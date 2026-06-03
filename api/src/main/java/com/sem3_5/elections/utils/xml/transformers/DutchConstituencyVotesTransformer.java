package com.sem3_5.elections.utils.xml.transformers;

import com.sem3_5.elections.model.Candidate;
import com.sem3_5.elections.model.Constituency;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.model.Votes;
import com.sem3_5.elections.repository.ConstituencyRepository;
import com.sem3_5.elections.repository.VotesRepository;
import com.sem3_5.elections.utils.xml.TagAndAttributeNames;
import com.sem3_5.elections.utils.xml.VotesTransformer;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Transforms constituency-level vote data into the appropriate model classes.
 * Handles aggregated party votes and constituency metadata (cast, counted, rejected votes)
 * from the Telling_kieskring XML files.
 */
public class DutchConstituencyVotesTransformer implements VotesTransformer, TagAndAttributeNames {
    private static final Logger log = LoggerFactory.getLogger(DutchConstituencyVotesTransformer.class);
    private final Election election;
    private final ConstituencyRepository constituencyRepository;
    private final VotesRepository votesRepository;
    private Party currentParty;
    private Constituency currentConstituency;
    private final Set<String> savedPartyVoteKeys = new HashSet<>();
    private final Set<String> savedCandidateVoteKeys = new HashSet<>();
    private final List<Votes> pendingVotes = new ArrayList<>();

    /**
     * Creates a new transformer for handling the votes at the constituency level. It expects an instance of
     * Election that can be used for storing the results.
     * @param election the election in which the votes wil be stored.
     * @param constituencyRepository the repository used to persist constituency data.
     * @param votesRepository the repository used to persist vote records.
     */
    public DutchConstituencyVotesTransformer(Election election, ConstituencyRepository constituencyRepository, VotesRepository votesRepository) {
        this.election = election;
        this.constituencyRepository = constituencyRepository;
        this.votesRepository = votesRepository;
    }

    private Party lookupParty(Map<String, String> electionData) {
        Long affiliationId = parseLongOrNull(electionData.get(AFFILIATION_IDENTIFIER_ID));
        if (affiliationId != null) {
            final Long aid = affiliationId;
            Party p = election.getParties().stream()
                    .filter(party -> aid.equals(party.getAffiliationId()))
                    .findFirst().orElse(null);
            if (p != null) return p;
        }
        String name = electionData.get(REGISTERED_NAME);
        return election.getParties().stream()
                .filter(p -> name != null && name.equals(p.getName()))
                .findFirst()
                .orElseThrow(NoSuchElementException::new);
    }

    @Override
    public void registerPartyVotes(boolean aggregated, Map<String, String> electionData) {
        if (!aggregated) return;

        String constituencyName = electionData.get(CONTEST_NAME);
        String constituencyId = electionData.get(CONTEST_IDENTIFIER_ID);
        String partyName = electionData.get(REGISTERED_NAME);
        String votesStr = electionData.get(VALID_VOTES);

        if (constituencyName == null || votesStr == null) return;
        if (partyName == null && electionData.get(AFFILIATION_IDENTIFIER_ID) == null) return;

        Long voteCount = parseLongOrNull(votesStr) == null ? 0 : parseLongOrNull(votesStr);

        // Ensure constituency exists before saving votes — metadata arrives after selections in the XML
        if (currentConstituency == null) {
            Long contestId = parseLongOrNull(constituencyId);
            currentConstituency = constituencyRepository
                    .findByElectionIdAndContestId(election.getId(), contestId)
                    .orElseGet(() -> {
                        Constituency c = new Constituency();
                        c.setContestId(contestId);
                        c.setElection(election);
                        c.setName(constituencyName);
                        c.setMunicipalities(new ArrayList<>());
                        return constituencyRepository.save(c);
                    });
        }

        try {
            Party party = lookupParty(electionData);
            currentParty = party;
            String partyKey = party.getAffiliationId() != null ? String.valueOf(party.getAffiliationId()) : partyName;
            String dedupeKey = constituencyName + ":" + partyKey;
            if (!savedPartyVoteKeys.contains(dedupeKey)) {
                savedPartyVoteKeys.add(dedupeKey);
                Votes votes = new Votes();
                votes.setConstituency(currentConstituency);
                votes.setParty(party);
                votes.setValidVotes((long) voteCount);
                pendingVotes.add(votes);
            }
        } catch (NoSuchElementException e) {
            log.warn("Party not found for constituency votes: {}", partyName);
            currentParty = null;
        }
    }

    @Override
    public void registerCandidateVotes(boolean aggregated, Map<String, String> electionData) {
        if (!aggregated || currentParty == null) return;

        // Constituency XML uses CandidateIdentifier Id (list position), not ShortCode.
        Long candidateId = parseLongOrNull(electionData.get(CANDIDATE_IDENTIFIER_ID));
        String constituencyId = electionData.get(CONTEST_IDENTIFIER_ID);
        String votesStr = electionData.get(VALID_VOTES);

        if (constituencyId == null || votesStr == null) return;

        Candidate candidate = currentParty.getCandidates().stream()
                .filter(c -> candidateId.equals(c.getListPosition()))
                .findFirst()
                .orElse(null);
        if (candidate == null) return;

        Long voteCount = parseLongOrNull(votesStr);
        if (voteCount == null) return;

        // Dedup: skip if this exact constituency+party+candidate combo was already saved
        String key = constituencyId + ":" + currentParty.getId() + ":" + candidateId;
        if (savedCandidateVoteKeys.contains(key)) return;
        savedCandidateVoteKeys.add(key);

        Votes votes = new Votes();
        votes.setConstituency(currentConstituency);
        votes.setParty(currentParty);
        votes.setCandidate(candidate);
        votes.setValidVotes((long) voteCount);
        pendingVotes.add(votes);
    }

    @Override
    public void registerMetadata(boolean aggregated, Map<String, String> electionData) {
        if (!aggregated) return;

        Long contestId = parseLongOrNull(electionData.get(CONTEST_IDENTIFIER_ID));

        // Constituency may already exist if registerPartyVotes ran first (selections precede metadata in the XML)
        Constituency constituency = constituencyRepository
                .findByElectionIdAndContestId(election.getId(), contestId)
                .orElseGet(() -> {
                    Constituency c = new Constituency();
                    c.setContestId(contestId);
                    c.setElection(election);
                    c.setName(electionData.get(CONTEST_NAME));
                    c.setMunicipalities(new ArrayList<>());
                    return c;
                });

        constituency.setCast(parseLongOrNull(electionData.get(CAST)));
        constituency.setTotalCounted(parseLongOrNull(electionData.get(TOTAL_COUNTED)));
        constituency.setInvalidVotes(parseLongOrNull(electionData.get(REJECTED_VOTES_INVALID)));
        constituency.setBlankVotes(parseLongOrNull(electionData.get(REJECTED_VOTES_BLANCO)));

        currentConstituency = constituencyRepository.save(constituency);
    }

    @Override
    public void flush() {
        if (!pendingVotes.isEmpty()) {
            votesRepository.saveAll(pendingVotes);
            pendingVotes.clear();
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
