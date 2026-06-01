package com.sem3_5.elections.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.sem3_5.elections.dto.MunicipalityResponse;
import com.sem3_5.elections.model.Municipality;

/**
 * Mapper that converts between Municipality JPA entities and their DTOs.
 */
/**
 * Mapper that converts between Municipality JPA entities and their DTOs.
 */
@Mapper(componentModel = "spring")
public interface MunicipalityMapper {

    @Mapping(target = "electionId", source = "election.id")
    MunicipalityResponse toResponse(Municipality municipality);
    List<MunicipalityResponse> toResponseList(List<Municipality> municipalities);
}
