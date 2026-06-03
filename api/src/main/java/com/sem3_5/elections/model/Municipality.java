package com.sem3_5.elections.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

/**
 * JPA entity representing a municipality.
 */
@Entity
@Table(name = "municipalities", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"election_id", "name"})
})
/**
 * JPA entity representing a Municipality in the domain model.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Municipality {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "election_id", nullable = false)
    private Election election;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "constituency_id")
    private Constituency constituency;

    @JsonIgnore
    @OneToMany(mappedBy = "municipality", fetch = FetchType.LAZY)
    private List<PollingStation> pollingStations = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "municipality", fetch = FetchType.LAZY)
    private List<Votes> votes = new ArrayList<>();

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
