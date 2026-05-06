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

import java.util.HashSet;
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
    private final Set<String> savedCandidateVoteKeys = new HashSet<>();
    private final Set<String> savedPollingStationPartyVoteKeys = new HashSet<>();
    private final Set<String> savedPollingStationCandidateVoteKeys = new HashSet<>();

    /**
     * Creates a new transformer for handling the votes at the municipality and polling station level.
     * @param election the election in which the votes will be stored.
     * @param municipalityRepository the repository used to persist municipality data.
     * @param constituencyRepository the repository used to look up constituency data.
     * @param pollingStationRepository the repository used to persist polling station data.
     * @param votesRepository the repository used to persist vote records.
     */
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

    @Override
    public void registerPartyVotes(boolean aggregated, Map<String, String> electionData) {
        String partyName = electionData.get(REGISTERED_NAME);
        String votesStr = electionData.get(VALID_VOTES);
        if (partyName == null || votesStr == null) return;

        Long voteCount = parseLongOrNull(votesStr);
        if (voteCount == null) return;

        if (aggregated) {
            if (currentMunicipalityName == null) return;

            boolean alreadyProcessed = election.getMunicipalityVotes()
                    .getOrDefault(currentMunicipalityName, Map.of())
                    .containsKey(partyName);

            election.addMunicipalityVotes(currentMunicipalityName, partyName, voteCount);

            try {
                Party party = election.getParty(partyName);
                currentParty = party;
                if (!alreadyProcessed) {
                    Votes votes = new Votes();
                    votes.setMunicipality(currentMunicipality);
                    votes.setParty(party);
                    votes.setValidVotes((long) voteCount);
                    votesRepository.save(votes);
                }
            } catch (NoSuchElementException e) {
                log.warn("Party not found for municipality votes: {}", partyName);
                currentParty = null;
            }
        } else {
            if (currentMunicipality == null) return;
            String stationId = electionData.get(REPORTING_UNIT_IDENTIFIER_ID);
            if (stationId == null) return;

            try {
                currentParty = election.getParty(partyName);
            } catch (NoSuchElementException e) {
                log.warn("Party not found for polling station votes: {}", partyName);
                currentParty = null;
                return;
            }

            currentPollingStation = pollingStationRepository
                    .findByElectionIdAndStationId(election.getId(), stationId)
                    .orElseGet(() -> {
                        PollingStation ps = new PollingStation();
                        ps.setStationId(stationId);
                        ps.setElectionId(electionData.get(ELECTION_IDENTIFIER_ID));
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
            votesRepository.save(votes);
        }
    }

    @Override
    public void registerCandidateVotes(boolean aggregated, Map<String, String> electionData) {
        if (currentParty == null) return;

        Long candidateId = parseLongOrNull(electionData.get(CANDIDATE_IDENTIFIER_ID));
        String votesStr = electionData.get(VALID_VOTES);
        if (votesStr == null) return;

        Candidate candidate = currentParty.getCandidateByListPosition(candidateId);
        if (candidate == null) {
            log.warn("Candidate not found at list position {} for party {}", candidateId, currentParty.getName());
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
            votes.setValidVotes((long) voteCount);
            votesRepository.save(votes);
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
            votesRepository.save(votes);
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
                        m.setElectionId(electionData.get(ELECTION_IDENTIFIER_ID));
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

            PollingStation station = pollingStationRepository
                    .findByElectionIdAndStationId(election.getId(), stationId)
                    .orElseGet(() -> {
                        PollingStation ps = new PollingStation();
                        ps.setStationId(stationId);
                        ps.setElectionId(electionData.get(ELECTION_IDENTIFIER_ID));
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

    private Long parseLongOrNull(String value) {
        if (value == null) return null;
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
