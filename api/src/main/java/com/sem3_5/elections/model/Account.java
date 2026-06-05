package com.sem3_5.elections.model;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * JPA entity representing a user account.
 */
/**
 * JPA entity representing a Account in the domain model.
 */
@Entity
@NoArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
@ToString(exclude = "hashedPassword")
public class Account {

    public enum Role { USER, ADMIN, DEV }

    @GeneratedValue(strategy = GenerationType.UUID)
    @Id
    private UUID id;

    @Column(name = "name", nullable = true)
    private String name;

    @Column(name = "email", nullable = false, unique = true)
    private String email = "";

    @Column(name = "profile_color", nullable = true)
    private String profileColor;

    @Column(name = "avatar_url", nullable = true)
    private String avatarUrl;

    @Column(name = "date_created", nullable = false, updatable = false)
    private LocalDateTime dateCreated;

    @PrePersist
    protected void onCreate() {
        if (dateCreated == null) dateCreated = LocalDateTime.now();
    }

    @Column(name = "email_replies", nullable = false)
    private boolean emailReplies = true;

    @Column(name = "email_likes", nullable = false)
    private boolean emailLikes = false;

    @Column(name = "email_news", nullable = false)
    private boolean emailNews = false;

    /** Email when an account the user follows posts a new forum. */
    @Column(name = "email_followed", nullable = false)
    private boolean emailFollowed = true;

    @Column(name = "role", nullable = false)
    @Enumerated(EnumType.STRING)
    private Role role = Role.USER;

    @Column(name = "password", nullable = false)
    private String hashedPassword = null;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "account_bookmarked_forums", joinColumns = @JoinColumn(name = "account_id"))
    @Column(name = "forum_id")
    private Set<Long> bookmarkedForumIds = new HashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "account_bookmarked_news", joinColumns = @JoinColumn(name = "account_id"))
    private Set<SavedNews> bookmarkedNews = new HashSet<>();

    @OneToMany(mappedBy = "author", fetch = FetchType.LAZY)
    private List<Forum> forums = new ArrayList<>();

    @OneToMany(mappedBy = "author", fetch = FetchType.LAZY)
    private List<Reply> replies = new ArrayList<>();

    public Account(String email, String name) {
        this.setEmail(email);
        this.setName(name);
    }
}
