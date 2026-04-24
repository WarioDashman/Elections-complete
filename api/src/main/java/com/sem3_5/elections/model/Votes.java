package com.sem3_5.elections.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

/**
 * Represents votes cast for a specific candidate/party in a constituency or polling station.
 * Tracks vote counts at various granularity levels (national, constituency, municipality, polling station).
 */
@Entity
@Table(name = "votes")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Votes {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String constituencyId;

    private String municipalityId;

    private String pollingStationId;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.MERGE)
    @JoinColumn(name = "party_id", nullable = false)
    @NotNull(message = "Party is required")
    private Party party;

    // candidate is nullable because a Selection can be for a party (no specific candidate)
    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.MERGE)
    @JoinColumn(name = "candidate_id")
    private Candidate candidate;

    @PositiveOrZero(message = "Valid votes must be zero or positive")
    private Long validVotes = 0L;  // the actual vote count for this party or candidate selection
}
