package com.sem3_5.elections.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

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

    @Column(name = "account_id", nullable = false)
    private UUID accountId;

    private String type;
    private String title;

    @Column(length = 500)
    private String body;

    private Long partyId;
    private String partyName;
    private Long forumId;

    private String actorId;
    private String actorName;

    private boolean read = false;

    private LocalDateTime createdAt;

    public Notification(UUID accountId, String type, String title, String body,
                        Long partyId, String partyName, Long forumId) {
        this.accountId = accountId;
        this.type = type;
        this.title = title;
        this.body = body;
        this.partyId = partyId;
        this.partyName = partyName;
        this.forumId = forumId;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
