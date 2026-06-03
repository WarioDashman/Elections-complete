package com.sem3_5.elections.utils.xml.transformers;

import com.sem3_5.elections.model.Candidate;
import com.sem3_5.elections.model.Constituency;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Municipality;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.model.PollingStation;
import com.sem3_5.elections.model.Votes;
import com.sem3_5.elections.repository.ConstituencyRepository;
import com.sem3_5.elections.repository.MunicipalityRepository;
import com.sem3_5.elections.repository.PollingStationRepository;
import com.sem3_5.elections.repository.VotesRepository;
import com.sem3_5.elections.utils.xml.TagAndAttributeNames;
import com.sem3_5.elections.utils.xml.VotesTransformer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Transforms municipality-level vote data into the appropriate model classes.
 * Handles aggregated party votes per municipality and municipality metadata
 * (cast, counted, rejected votes) from the Telling_gemeente XML files.
 * Also handles per-polling-station (ReportingUnitVotes) data from the same files.
 */
public class DutchMunicipalityVotesTransformer implements VotesTransformer, TagAndAttributeNames {
    private static final Logger log = LoggerFactory.getLogger(DutchMunicipalityVotesTransformer.class);
    private final Election election;
    private final MunicipalityRepository municipalityRepository;
    private final ConstituencyRepository constituencyRepository;
    private final PollingStationRepository pollingStationRepository;
    private final VotesRepository votesRepository;
    private String currentMunicipalityName;
    private Municipality currentMunicipality;
    private PollingStation currentPollingStation;
    private Party currentParty;
    private final Set<String> savedMunicipalityPartyVoteKeys = new HashSet<>();
    private final Set<String> savedCandidateVoteKeys = new HashSet<>();
    private final Set<String> savedPollingStationPartyVoteKeys = new HashSet<>();
    private final Set<String> savedPollingStationCandidateVoteKeys = new HashSet<>();

    // Batch accumulator for votes — flushed after each file via flush()
    private final List<Votes> pendingVotes = new ArrayList<>(2000);

    // In-memory cache for polling stations to avoid repeated DB lookups per party
    private final Map<String, PollingStation> pollingStationCache = new HashMap<>();

    public DutchMunicipalityVotesTransformer(Election election,
                                             MunicipalityRepository municipalityRepository,
                                             ConstituencyRepository constituencyRepository,
                                             PollingStationRepository pollingStationRepository,
                                             VotesRepository votesRepository) {
        this.election = election;
        this.municipalityRepository = municipalityRepository;
        this.constituencyRepository = constituencyRepository;
        this.pollingStationRepository = pollingStationRepository;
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
        String votesStr = electionData.get(VALID_VOTES);
        if (votesStr == null) return;

        Long voteCount = parseLongOrNull(votesStr);
        if (voteCount == null) return;

        if (aggregated) {
            if (currentMunicipalityName == null) return;

            try {
                Party party = lookupParty(electionData);
                currentParty = party;
                String partyKey = party.getAffiliationId() != null ? String.valueOf(party.getAffiliationId()) : party.getName();
                String dedupeKey = currentMunicipalityName + ":" + partyKey;
                if (!savedMunicipalityPartyVoteKeys.contains(dedupeKey)) {
                    savedMunicipalityPartyVoteKeys.add(dedupeKey);
                    Votes votes = new Votes();
                    votes.setMunicipality(currentMunicipality);
                    votes.setParty(party);
                    votes.setValidVotes(voteCount);
                    pendingVotes.add(votes);
                }
            } catch (NoSuchElementException e) {
                log.warn("Party not found for municipality votes: {}", electionData.get(REGISTERED_NAME));
                currentParty = null;
            }
        } else {
            if (currentMunicipality == null) return;
            String stationId = electionData.get(REPORTING_UNIT_IDENTIFIER_ID);
            if (stationId == null) return;

            try {
                currentParty = lookupParty(electionData);
            } catch (NoSuchElementException e) {
                log.warn("Party not found for polling station votes: {}", electionData.get(REGISTERED_NAME));
                currentParty = null;
                return;
            }

            // Use in-memory cache to avoid a DB lookup for every party in every polling station
            currentPollingStation = pollingStationCache.computeIfAbsent(stationId, id -> {
                PollingStation ps = new PollingStation();
                ps.setStationId(id);
                ps.setElection(election);
                ps.setMunicipality(currentMunicipality);
                ps.setName(electionData.get(REPORTING_UNIT_IDENTIFIER));
                return pollingStationRepository.save(ps);
            });

            String dedupeKey = stationId + ":" + currentParty.getId();
            if (savedPollingStationPartyVoteKeys.contains(dedupeKey)) return;
            savedPollingStationPartyVoteKeys.add(dedupeKey);

            Votes votes = new Votes();
            votes.setPollingStation(currentPollingStation);
            votes.setParty(currentParty);
            votes.setValidVotes(voteCount);
            pendingVotes.add(votes);
        }
    }

    @Override
    public void registerCandidateVotes(boolean aggregated, Map<String, String> electionData) {
        if (currentParty == null) return;

        Long candidateId = parseLongOrNull(electionData.get(CANDIDATE_IDENTIFIER_ID));
        String votesStr = electionData.get(VALID_VOTES);
        if (votesStr == null) return;

        Candidate candidate = currentParty.getCandidates().stream()
                .filter(c -> candidateId.equals(c.getListPosition()))
                .findFirst()
                .orElse(null);
        if (candidate == null) {
            log.debug("Candidate not found at list position {} for party {}", candidateId, currentParty.getName());
            return;
        }

        Long voteCount = parseLongOrNull(votesStr);
        if (voteCount == null) return;

        if (aggregated) {
            if (currentMunicipalityName == null) return;

            String key = currentMunicipalityName + ":" + currentParty.getId() + ":" + candidateId;
            if (savedCandidateVoteKeys.contains(key)) return;
            savedCandidateVoteKeys.add(key);

            Votes votes = new Votes();
            votes.setMunicipality(currentMunicipality);
            votes.setParty(currentParty);
            votes.setCandidate(candidate);
            votes.setValidVotes(voteCount);
            pendingVotes.add(votes);
        } else {
            if (currentPollingStation == null) return;

            String key = currentPollingStation.getStationId() + ":" + currentParty.getId() + ":" + candidateId;
            if (savedPollingStationCandidateVoteKeys.contains(key)) return;
            savedPollingStationCandidateVoteKeys.add(key);

            Votes votes = new Votes();
            votes.setPollingStation(currentPollingStation);
            votes.setParty(currentParty);
            votes.setCandidate(candidate);
            votes.setValidVotes(voteCount);
            pendingVotes.add(votes);
        }
    }

    @Override
    public void registerMetadata(boolean aggregated, Map<String, String> electionData) {
        if (aggregated) {
            Long contestId = parseLongOrNull(electionData.get(CONTEST_IDENTIFIER_ID));
            Constituency constituency = constituencyRepository
                    .findByElectionIdAndContestId(election.getId(), contestId)
                    .orElse(null);

            String municipalityName = electionData.get(AUTHORITY_IDENTIFIER);
            currentMunicipalityName = municipalityName;

            currentMunicipality = municipalityRepository.findByElectionIdAndName(election.getId(), municipalityName)
                    .orElseGet(() -> {
                        Municipality m = new Municipality();
                        m.setElection(election);
                        m.setConstituency(constituency);
                        m.setName(municipalityName);
                        m.setCast(parseLongOrNull(electionData.get(CAST)));
                        m.setTotalCounted(parseLongOrNull(electionData.get(TOTAL_COUNTED)));
                        m.setInvalidVotes(parseLongOrNull(electionData.get(REJECTED_VOTES_INVALID)));
                        m.setBlankVotes(parseLongOrNull(electionData.get(REJECTED_VOTES_BLANCO)));
                        return municipalityRepository.save(m);
                    });
        } else {
            String stationId = electionData.get(REPORTING_UNIT_IDENTIFIER_ID);
            if (stationId == null || currentMunicipality == null) return;

            // Use in-memory cache — the station was already created in registerPartyVotes
            PollingStation station = pollingStationCache.computeIfAbsent(stationId, id -> {
                PollingStation ps = new PollingStation();
                ps.setStationId(id);
                ps.setElection(election);
                ps.setMunicipality(currentMunicipality);
                ps.setName(electionData.get(REPORTING_UNIT_IDENTIFIER));
                return ps;
            });

            station.setCast(parseLongOrNull(electionData.get(CAST)));
            station.setTotalCounted(parseLongOrNull(electionData.get(TOTAL_COUNTED)));
            station.setInvalidVotes(parseLongOrNull(electionData.get(REJECTED_VOTES_INVALID)));
            station.setBlankVotes(parseLongOrNull(electionData.get(REJECTED_VOTES_BLANCO)));
            pollingStationRepository.save(station);
        }
    }

    /**
     * Flushes all accumulated votes to the database in a single batch call.
     * Called by the parser after each file is fully processed.
     */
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
