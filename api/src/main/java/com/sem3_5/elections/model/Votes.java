package com.sem3_5.elections.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Votes {
    @Id
    private Long id;
    private String constituencyId;
    private String municipalityId;
    private String pollingStationId;
    private Long partyId;
    private Long candidateId;
    private int validVotes;
}
