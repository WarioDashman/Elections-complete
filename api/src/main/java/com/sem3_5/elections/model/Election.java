package com.sem3_5.elections.model;
  
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;
 
import java.time.LocalDate;
import java.util.*;
 
 
/**
* This will hold the information for one specific election.<br/>
* <b>This class is by no means production ready! You need to alter it extensively!</b><br/>
* Beside an ID, the election date and a list containing all the parties involved in this election, there
* is a lot of data, directly or indirectly, missing!
*/
public class Election {
    @Id
    private final String id;
    private String name;
    private LocalDate electionDate;

    @Transient
    private final List<Party> parties = new ArrayList<>();
 
    @Transient
    private final Map<String, Map<String, Integer>> constituencyVotes = new HashMap<>();
 
    public Election(String id) {
        this.id = id;
    }
 
    public String getId() {
        return id;
    }
 
    public String getName() {
        return name;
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
 
    public Map<String, Map<String, Integer>> getConstituencyVotes() {
        return constituencyVotes;
    }
 
    public void addConstituencyVotes(String constituency, String party, int votes) {
        constituencyVotes
                .computeIfAbsent(constituency, k -> new HashMap<>())
                .put(party, votes);
    }
    @Override
    public String toString() {
        return "You have to create a proper election model yourself!";
    }
}