package com.sem3_5.elections.model;
  
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
 
 
/**
 * This will hold the information for one specific election.<br/>
 * <b>This class is by no means production ready! You need to alter it extensively!</b><br/>
 * Beside an ID, the election date and a list containing all the parties involved in this election, there
 * is a lot of data, directly or indirectly, missing!
 */
/**
 * JPA entity representing a Election in the domain model.
 */
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Election {
    @Id
    private String id;
    private String name;
    private LocalDate electionDate;
    private String electionCategory;   // e.g. "TK" for Tweede Kamer
    private Long numberOfSeats;         // total seats available, e.g. 150
    private Long preferenceThreshold;   // votes needed for a preference seat, e.g. 25

    // National-level vote totals from the Totaaltelling XML file
    private Long nationalCast;          // total ballots cast across the country
    private Long nationalTotalCounted;  // total valid + blank + invalid ballots counted
    private Long nationalBlankVotes;    // blank ballots (blanco)
    private Long nationalInvalidVotes;  // invalid ballots (ongeldig)

    @Transient
    private final List<Party> parties = new ArrayList<>();

    public Election(String id) {
        this.id = id;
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

    public void addParty(Party party) {
        parties.add(party);
    }
 
    public Party getParty(String partyName) {
        if (partyName == null) throw new NoSuchElementException("Party name is null");
        for (Party party : parties) {
            if (partyName.equals(party.getName())) {
                return party;
            }
        }
        throw new NoSuchElementException("Party not found: " + partyName);
    }

    public Party getPartyByAffiliationId(Long affiliationId) {
        if (affiliationId == null) throw new NoSuchElementException("Affiliation ID is null");
        for (Party party : parties) {
            if (affiliationId.equals(party.getAffiliationId())) {
                return party;
            }
        }
        throw new NoSuchElementException("Party not found for affiliationId: " + affiliationId);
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
}