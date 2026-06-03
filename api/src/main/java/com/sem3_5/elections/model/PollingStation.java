package com.sem3_5.elections.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * JPA entity representing a polling station.
 */
@Entity
@Table(name = "polling_stations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PollingStation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    private Long id;

    @Column(name = "station_id", nullable = false)
    private String stationId;
    
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "election_id", nullable = false)
    private Election election;

    @JsonProperty("electionId")
    public String getElectionId() {
        return election != null ? election.getId() : null;
    }

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    private Municipality municipality;

    @JsonProperty("municipalityId")
    public Long getMunicipalityId() {
        return municipality != null ? municipality.getId() : null;
    }

    @Column(name = "name")
    private String name;

    @Column(name = "votes_cast")
    private Long cast;

    @Column(name = "total_counted")
    private Long totalCounted;

    @Column(name = "invalid_votes")
    private Long invalidVotes;

    @Column(name = "blank_votes")
    private Long blankVotes;

    @JsonIgnore
    @OneToMany(mappedBy = "pollingStation", fetch = FetchType.LAZY)
    private List<Votes> votes = new ArrayList<>();
}
