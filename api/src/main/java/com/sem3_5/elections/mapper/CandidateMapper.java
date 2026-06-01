package com.sem3_5.elections.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.sem3_5.elections.dto.CandidateDetailResponse;
import com.sem3_5.elections.dto.CandidateResponse;
import com.sem3_5.elections.model.Candidate;

/**
 * Mapper that converts between Candidate JPA entities and their DTOs.
 */
@Mapper(componentModel = "spring")
public interface CandidateMapper {

    @Mapping(target = "electionId", source = "election.id")
    @Mapping(target = "partyName", expression = "java(candidate.getParty() != null ? candidate.getParty().getName() : null)")
    CandidateResponse toResponse(Candidate candidate);

    List<CandidateResponse> toResponseList(List<Candidate> candidates);

    /**
     * Maps a Candidate to a CandidateDetailResponse including all Wikidata-enriched fields
     * stored directly on the model.
     */
    @Mapping(target = "electionId", source = "election.id")
    @Mapping(target = "partyName", expression = "java(candidate.getParty() != null ? candidate.getParty().getName() : null)")
    @Mapping(target = "occupations",   source = "occupations")
    @Mapping(target = "positionsHeld", source = "positionsHeld")
    @Mapping(target = "educatedAt",    source = "educatedAt")
    @Mapping(target = "notableWorks",  source = "notableWorks")
    @Mapping(target = "awards",        source = "awards")
    @Mapping(target = "languages",     source = "languages")
    CandidateDetailResponse toDetailResponse(Candidate candidate);
}
