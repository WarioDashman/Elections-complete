package com.sem3_5.elections.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.sem3_5.elections.dto.ConstituencyResponse;
import com.sem3_5.elections.model.Constituency;

/**
 * Mapper that converts between Constituency JPA entities and their DTOs.
 */
/**
 * Mapper that converts between Constituency JPA entities and their DTOs.
 */
@Mapper(componentModel = "spring")
public interface ConstituencyMapper {

    @Mapping(target = "electionId", source = "election.id")
    ConstituencyResponse toResponse(Constituency constituency);
    List<ConstituencyResponse> toResponseList(List<Constituency> constituencies);
}
