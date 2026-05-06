package com.sem3_5.elections.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ElectionResponse {
    private String id;
    private String name;
    private LocalDate electionDate;
    private String electionCategory;
    private Long numberOfSeats;
    private Long preferenceThreshold;
    private Long nationalCast;
    private Long nationalTotalCounted;
    private Long nationalBlankVotes;
    private Long nationalInvalidVotes;
}
