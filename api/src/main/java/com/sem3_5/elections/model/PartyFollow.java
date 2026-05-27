package com.sem3_5.elections.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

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

    @Column(name = "account_id", nullable = false)
    private UUID accountId;

    @Column(name = "party_id", nullable = false)
    private Long partyId;

    @Column(name = "election_id", nullable = false)
    private String electionId;

    private LocalDateTime followedAt;

    public PartyFollow(UUID accountId, Long partyId, String electionId) {
        this.accountId = accountId;
        this.partyId = partyId;
        this.electionId = electionId;
    }

    @PrePersist
    protected void onCreate() {
        followedAt = LocalDateTime.now();
    }
}
