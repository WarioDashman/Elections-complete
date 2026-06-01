package com.sem3_5.elections.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * JPA entity representing an in-app notification.
 */
/**
 * JPA entity representing a Notification in the domain model.
 */
@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    private String type;
    private String title;

    @Column(length = 500)
    private String body;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "party_id")
    private Party party;

    /** Denormalized party name for display without an extra join. */
    private String partyName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "forum_id")
    private Forum forum;

    private String actorId;
    private String actorName;

    @Column(name = "is_read")
    private boolean isRead = false;

    private LocalDateTime createdAt;

    public Notification(Account account, String type, String title, String body,
                        Party party, String partyName, Forum forum) {
        this.account = account;
        this.type = type;
        this.title = title;
        this.body = body;
        this.party = party;
        this.partyName = partyName;
        this.forum = forum;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
