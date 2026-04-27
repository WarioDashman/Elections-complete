package com.sem3_5.elections.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.sem3_5.elections.dto.CandidateResponse;
import com.sem3_5.elections.model.Candidate;

@Mapper(componentModel = "spring")
public interface CandidateMapper {

    CandidateResponse toResponse(Candidate candidate);
    List<CandidateResponse> toResponseList(List<Candidate> candidates);
}
