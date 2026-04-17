package com.sem3_5.elections.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "municipalities", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"election_id", "name"})
})
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Municipality {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "election_id", nullable = false)
    private String electionId;

    @ManyToOne
    @JoinColumn(name = "constituency_id")
    private Constituency constituency;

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
