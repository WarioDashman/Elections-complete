package com.sem3_5.elections.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "constituencies", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"election_id", "name"})
})
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Constituency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "contest_id")
    private String contestId;

    @Column(name = "election_id", nullable = false)
    private String electionId;

    @Column(name = "name")
    private String name;

    @Column(name = "votes_cast")
    private Integer cast;

    @Column(name = "total_counted")
    private Integer totalCounted;

    @Column(name = "invalid_votes")
    private Integer invalidVotes;

    @Column(name = "blank_votes")
    private Integer blankVotes;
}
