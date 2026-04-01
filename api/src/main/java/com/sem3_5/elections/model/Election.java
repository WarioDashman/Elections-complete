package com.sem3_5.elections.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.util.*;
import jakarta.persistence.*;


/**
 * This will hold the information for one specific election.<br/>
 * <b>This class is by no means production ready! You need to alter it extensively!</b><br/>
 * Beside an ID, the election date and a list containing all the parties involved in this election, there
 * is a lot of data, directly or indirectly, missing!
 */
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class Election {
    @Id
    private String id;
    private String name;
    private LocalDate electionDate;
    @OneToMany
    private List<Party> parties = new ArrayList<>();
    @Transient
    private Map<String, Map<String, Integer>> constituencyVotes = new HashMap<>();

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

    public void addConstituencyVotes(String constituency, String party, int votes) {
        constituencyVotes
                .computeIfAbsent(constituency, k -> new HashMap<>())
                .put(party, votes);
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
}
