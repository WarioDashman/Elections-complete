package com.sem3_5.elections.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents a political party's stance on a specific question in the voting guide.
 */
/**
 * JPA entity representing a PartyPosition in the domain model.
 */
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PartyPosition {

    public enum Position {
        AGREE, DISAGREE, NEUTRAL
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id")
    private Question question;

    /**
     * Proper FK to the Party entity. May be null if election data is not yet loaded
     * when the voting guide is seeded; the partyName field is used as a fallback.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "party_id")
    private Party party;

    /** Denormalized name used for display and as fallback when party FK is null. */
    private String partyName;

    @Enumerated(EnumType.STRING)
    private Position position;
}
