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

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "party_id")
    private Party party;

    private String partyName;

    @Enumerated(EnumType.STRING)
    private Position position;
}
