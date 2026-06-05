package com.sem3_5.elections.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * JPA entity storing a user's request to be reminded of a Tweede Kamer debate.
 * The scheduler queries this table daily and sends an email the day before the debate.
 */
@Entity
@Table(name = "debate_reminders",
       uniqueConstraints = @UniqueConstraint(columnNames = {"account_id", "debate_id"}))
@Getter
@Setter
@NoArgsConstructor
public class DebateReminder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Column(name = "debate_id", nullable = false)
    private String debateId;

    @Column(nullable = false)
    private String debateTitle;

    @Column(nullable = false)
    private LocalDate debateDate;

    private String debateTime;
}
