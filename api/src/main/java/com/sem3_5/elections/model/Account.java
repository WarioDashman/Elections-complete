package com.sem3_5.elections.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.Random;
import java.util.UUID;

@NamedQueries({
        @NamedQuery(name="Accounts_find_by_email",
                query = "select a from Account a where a.email = ?1")
})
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

    @Enumerated(EnumType.STRING)
    private Role role = Role.USER;

    @JsonIgnore
    private String hashedPassword = null;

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
