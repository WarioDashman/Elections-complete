package com.sem3_5.elections.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
    @Column(name = "station_id", unique = true, nullable = false)
    private String stationId;
    @Column(name = "election_id", unique = true, nullable = false)
    private String electionId;

    @ManyToOne(fetch = FetchType.LAZY)
    private Municipality municipality;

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
}
