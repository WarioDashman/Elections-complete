package com.sem3_5.elections.model;

import java.util.Objects;

/**
 * Currently a very minimal set of information is being tracked for each candidate.
 */
public class Candidate {
    private final String firstName;
    private final String lastName;

    public Candidate(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }
}
