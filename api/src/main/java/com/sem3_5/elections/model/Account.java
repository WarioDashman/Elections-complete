package com.sem3_5.elections.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Random;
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

    private String name;
    private String email = "";
    private String profileColor;
    private String avatarUrl;

    private LocalDateTime memberSince;

    @PrePersist
    protected void onCreate() {
        if (memberSince == null) memberSince = LocalDateTime.now();
    }

    private boolean emailReplies = true;
    private boolean emailLikes   = false;
    private boolean emailNews    = false;

    @Enumerated(EnumType.STRING)
    private Role role = Role.USER;

    @JsonIgnore
    private String hashedPassword = null;

    @JsonIgnore
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "account_bookmarked_forums", joinColumns = @JoinColumn(name = "account_id"))
    @Column(name = "forum_id")
    private Set<Long> bookmarkedForumIds = new HashSet<>();

    @JsonIgnore
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "account_bookmarked_news", joinColumns = @JoinColumn(name = "account_id"))
    private Set<SavedNews> bookmarkedNews = new HashSet<>();

    public Account(String email, String name) {
        this.setEmail(email);
        this.setName(name);
    }

    private static Random randomizer = new Random();

    public static Account createSample() {
        return createSample(callNames[randomizer.nextInt(Account.callNames.length)]);
    }
    public static Account createSample(String callName) {
        return new Account(callName.toLowerCase()+"@hva.nl", callName);
    }

    private static final String[] callNames = {
            "Boekenwurm", "Pageturner", "Papiervreter", "Hobbyist", "Philosopher", "Journalist", "Scientist", "Teacher"
    };

}
