package com.sem3_5.elections.model;
  
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.*;
 
 
/**
 * This will hold the information for one specific election.<br/>
 * <b>This class is by no means production ready! You need to alter it extensively!</b><br/>
 * Beside an ID, the election date and a list containing all the parties involved in this election, there
 * is a lot of data, directly or indirectly, missing!
 */
@Entity
@AllArgsConstructor
@Getter
@Setter
public class Election {
    @Id
    private final String id;
    private String name;
    private LocalDate electionDate;

    @Transient
    private final List<Party> parties = new ArrayList<>();

    @Transient
    private final Map<String, Map<String, Integer>> constituencyVotes = new HashMap<>();

    @Transient
    private final Map<String, Map<String, Integer>> municipalityVotes = new HashMap<>();
 
    public Election(String id) {
        this.id = id;
    }
 
    public String getId() {
        return id;
    }
 
    public String getName() {
        return name;
    }

        public Candidate getCandidateByFirstNameAndLastName(String firstName, String lastName) {
        if (firstName == null || lastName == null) return null;

        String normalizedInputFirst = normalizeString(firstName);
        String normalizedInputLast = normalizeString(lastName);

        for (Party party : parties) {
            for (Candidate candidate : party.getCandidates()) {
                String normalizedCandidateFirst = normalizeString(candidate.getFirstName());
                String normalizedCandidateLast = normalizeString(candidate.getLastName());

                if (normalizedCandidateFirst.equalsIgnoreCase(normalizedInputFirst)
                        && normalizedCandidateLast.equalsIgnoreCase(normalizedInputLast)) {
                    return candidate;
                }
            }
        }
        return null;
    }

    private String normalizeString(String input) {
        if (input == null) return "";

        String normalized = java.text.Normalizer.normalize(input, java.text.Normalizer.Form.NFD);

        normalized = normalized.replaceAll("\\p{M}", "");

        normalized = normalized.replaceAll("[^\\p{IsAlphabetic}]", "");

        normalized = normalized.toLowerCase().trim();

        return normalized;
    }
 
    public void setName(String name) {
        this.name = name;
    }
 
    public LocalDate getElectionDate() {
        return electionDate;
    }
 
    public void setElectionDate(LocalDate electionDate) {
        this.electionDate = electionDate;
    }
 
    // @JsonIgnore
    public List<Party> getParties() {
        return parties;
    }
 
    public void addParty(Party party) {
        parties.add(party);
    }
 
    public Party getParty(String partyId) {
        for (Party party : parties) {
            if (party.getName().equals(partyId)) {
                return party;
            }
        }
        // This should never occur!
        throw new NoSuchElementException("No party with id " + partyId);
    }

    public List<Candidate> getCandidates() {
        List<Candidate> allCandidates = new ArrayList<>();
        for (Party party : parties) {
            allCandidates.addAll(party.getCandidates());
        }
        return allCandidates;
    }

    public Map<String, Map<String, Integer>> getConstituencyVotes() {
        return constituencyVotes;
    }

    public void addConstituencyVotes(String constituency, String party, int votes) {
        constituencyVotes
                .computeIfAbsent(constituency, k -> new HashMap<>())
                .put(party, votes);
    }

    public Map<String, Map<String, Integer>> getMunicipalityVotes() {
        return municipalityVotes;
    }

    public void addMunicipalityVotes(String municipality, String party, int votes) {
        municipalityVotes
                .computeIfAbsent(municipality, k -> new HashMap<>())
                .put(party, votes);
    }

    public Candidate getCandidateByShortCode(String shortCode) {
        if (shortCode == null) return null;
        for (Party party : parties) {
            for (Candidate candidate : party.getCandidates()) {
                if (shortCode.equals(candidate.getShortCode())) {
                    return candidate;
                }
            }
        }
        return null;
    }
    @Override
    public String toString() {
        return "You have to create a proper election model yourself!";
    }
}