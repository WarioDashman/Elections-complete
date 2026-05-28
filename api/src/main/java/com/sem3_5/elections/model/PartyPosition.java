package com.sem3_5.elections.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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

    @ManyToOne
    @JoinColumn(name = "question_id")
    private Question question;

    private String partyName;

    @Enumerated(EnumType.STRING)
    private Position position;
}
