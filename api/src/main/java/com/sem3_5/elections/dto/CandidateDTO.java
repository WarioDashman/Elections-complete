package com.sem3_5.elections.dto;

public class CandidateDTO {
    private Long id;
    private String firstName;
    private String lastName;
    private Long nationalVotes;

    public CandidateDTO() {}

    public CandidateDTO(Long id, String firstName, String lastName, Long nationalVotes) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.nationalVotes = nationalVotes;
    }

    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public Long getNationalVotes() { return nationalVotes; }
}