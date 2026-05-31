package com.sem3_5.elections.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.sem3_5.elections.dto.CandidateResponse;
import com.sem3_5.elections.model.Candidate;

/**
 * Mapper that converts between Candidate JPA entities and their DTOs.
 */
/**
 * Mapper that converts between Candidate JPA entities and their DTOs.
 */
@Mapper(componentModel = "spring")
public interface CandidateMapper {

    @Mapping(target = "electionId", source = "election.id")
    @Mapping(target = "partyName", expression = "java(candidate.getParty() != null ? candidate.getParty().getName() : null)")
    CandidateResponse toResponse(Candidate candidate);
    List<CandidateResponse> toResponseList(List<Candidate> candidates);
}
