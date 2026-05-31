package com.sem3_5.elections.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * JPA entity representing a user's follow of a political party.
 */
@Entity
@Table(name = "party_follows",
       uniqueConstraints = @UniqueConstraint(columnNames = {"account_id", "party_id"}))
/**
 * JPA entity representing a PartyFollow in the domain model.
 */
@Getter
@Setter
@NoArgsConstructor
public class PartyFollow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "party_id", nullable = false)
    private Party party;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "election_id", nullable = false)
    private Election election;

    private LocalDateTime followedAt;

    public PartyFollow(Account account, Party party, Election election) {
        this.account = account;
        this.party = party;
        this.election = election;
    }

    @PrePersist
    protected void onCreate() {
        followedAt = LocalDateTime.now();
    }
}
