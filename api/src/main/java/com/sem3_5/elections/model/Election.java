package com.sem3_5.elections.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * JPA entity representing a Dutch election (e.g. TK2023).
 */
@Entity
@Table(name = "elections")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Election {

    @Id
    @Column(name = "id", nullable = false)
    private String id;

    @Column(name = "name")
    private String name;

    @Column(name = "election_date")
    private LocalDate electionDate;

    @Column(name = "election_category")
    private String electionCategory;

    @Column(name = "number_of_seats")
    private Long numberOfSeats;

    @Column(name = "preference_threshold")
    private Long preferenceThreshold;

    @Column(name = "national_cast")
    private Long nationalCast;

    @Column(name = "national_total_counted")
    private Long nationalTotalCounted;

    @Column(name = "national_blank_votes")
    private Long nationalBlankVotes;

    @Column(name = "national_invalid_votes")
    private Long nationalInvalidVotes;

    @JsonIgnore
    @OneToMany(mappedBy = "election", fetch = FetchType.LAZY)
    private List<Party> parties = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "election", fetch = FetchType.LAZY)
    private List<Candidate> candidates = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "election", fetch = FetchType.LAZY)
    private List<Constituency> constituencies = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "election", fetch = FetchType.LAZY)
    private List<Municipality> municipalities = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "election", fetch = FetchType.LAZY)
    private List<PollingStation> pollingStations = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "election", fetch = FetchType.LAZY)
    private List<Forum> forums = new ArrayList<>();

    public Election(String id) {
        this.id = id;
    }
}
