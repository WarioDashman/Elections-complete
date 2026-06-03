package com.sem3_5.elections.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * JPA entity representing a political party.
 */
@Entity
@Table(name = "parties", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"election_id", "affiliation_id"})
})
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Party {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "affiliation_id")
    private Long affiliationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "election_id", nullable = false)
    private Election election;

    @Column(name = "elected", nullable = false)
    private boolean elected;
    
    @Column(name = "national_votes")
    private Long nationalVotes;

    @JsonIgnore
    @OneToMany(mappedBy = "party", fetch = FetchType.LAZY)
    private List<Candidate> candidates = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "party", fetch = FetchType.LAZY)
    private List<Forum> forums = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "party", fetch = FetchType.LAZY)
    private List<Votes> votes = new ArrayList<>();

}
