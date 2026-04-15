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

import java.util.HashSet;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * Transforms constituency-level vote data into the appropriate model classes.
 * Handles aggregated party votes and constituency metadata (cast, counted, rejected votes)
 * from the Telling_kieskring XML files.
 */
public class DutchConstituencyVotesTransformer implements VotesTransformer, TagAndAttributeNames {
    private final Election election;
    private final ConstituencyRepository constituencyRepository;
    private final VotesRepository votesRepository;
    private Party currentParty;
    private final Set<String> savedCandidateVoteKeys = new HashSet<>();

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

    @Override
    public void registerPartyVotes(boolean aggregated, Map<String, String> electionData) {
        if (!aggregated) return;

        String constituencyName = electionData.get(CONTEST_NAME);
        String constituencyId = electionData.get(CONTEST_IDENTIFIER_ID);
        String partyName = electionData.get(REGISTERED_NAME);
        String votesStr = electionData.get(VALID_VOTES);

        if (constituencyName == null || partyName == null || votesStr == null) return;

        int voteCount = parseIntOrNull(votesStr) == null ? 0 : parseIntOrNull(votesStr);

        // Check before adding so we can detect if this file is a duplicate
        boolean alreadyProcessed = election.getConstituencyVotes()
                .getOrDefault(constituencyName, Map.of())
                .containsKey(partyName);

        election.addConstituencyVotes(constituencyName, partyName, voteCount);

        try {
            Party party = election.getParty(partyName);
            currentParty = party;
            if (!alreadyProcessed) {
                Votes votes = new Votes();
                votes.setConstituencyId(constituencyId);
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
        if (!aggregated || currentParty == null) return;

        // Constituency XML uses CandidateIdentifier Id (list position), not ShortCode.
        String candidateIdStr = electionData.get(CANDIDATE_IDENTIFIER_ID);
        String constituencyId = electionData.get(CONTEST_IDENTIFIER_ID);
        String votesStr = electionData.get(VALID_VOTES);

        if (candidateIdStr == null || constituencyId == null || votesStr == null) return;

        Integer listPosition = parseIntOrNull(candidateIdStr);
        if (listPosition == null) return;

        Candidate candidate = currentParty.getCandidateByListPosition(listPosition);
        if (candidate == null) return;

        Integer voteCount = parseIntOrNull(votesStr);
        if (voteCount == null) return;

        // Dedup: skip if this exact constituency+party+candidate combo was already saved
        String key = constituencyId + ":" + currentParty.getId() + ":" + listPosition;
        if (savedCandidateVoteKeys.contains(key)) return;
        savedCandidateVoteKeys.add(key);

        Votes votes = new Votes();
        votes.setConstituencyId(constituencyId);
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
                .orElseGet(() -> {
                    Constituency c = new Constituency();
                    c.setContestId(contestId);
                    c.setElectionId(election.getId());
                    c.setName(electionData.get(CONTEST_NAME));
                    return c;
                });

        constituency.setCast(parseIntOrNull(electionData.get(CAST)));
        constituency.setTotalCounted(parseIntOrNull(electionData.get(TOTAL_COUNTED)));
        constituency.setInvalidVotes(parseIntOrNull(electionData.get(REJECTED_VOTES_INVALID)));
        constituency.setBlankVotes(parseIntOrNull(electionData.get(REJECTED_VOTES_BLANCO)));

        constituencyRepository.save(constituency);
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
