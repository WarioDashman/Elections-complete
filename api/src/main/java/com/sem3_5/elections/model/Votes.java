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

    @NotNull(message = "Constituency ID is required")
    private String constituencyId;

    private String municipalityId;

    private String pollingStationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "party_id", nullable = false)
    @NotNull(message = "Party is required")
    private Party party;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id", nullable = false)
    @NotNull(message = "Candidate is required")
    private Candidate candidate;

    @PositiveOrZero(message = "Blank votes must be zero or positive")
    private Long blankVotes = 0L;

    @PositiveOrZero(message = "Invalid votes must be zero or positive")
    private Long invalidVotes = 0L;

    @PositiveOrZero(message = "Cast votes must be zero or positive")
    @Column(name = "cast_count")
    private Long cast = 0L;

    @PositiveOrZero(message = "Total counted must be zero or positive")
    private Long totalCounted = 0L;
}
