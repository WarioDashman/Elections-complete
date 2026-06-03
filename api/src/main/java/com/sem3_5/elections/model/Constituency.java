package com.sem3_5.elections.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.*;

/**
 * JPA entity representing a constituency.
 */
@Entity
@Table(name = "constituencies", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"election_id", "contest_id"})
})
/**
 * JPA entity representing a Constituency in the domain model.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Constituency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "contest_id")
    private Long contestId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "election_id", nullable = false)
    private Election election;

    @JsonIgnore
    @OneToMany(mappedBy = "constituency", fetch = FetchType.LAZY)
    private List<Municipality> municipalities;

    @JsonIgnore
    @OneToMany(mappedBy = "constituency", fetch = FetchType.LAZY)
    private List<Votes> votes;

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
