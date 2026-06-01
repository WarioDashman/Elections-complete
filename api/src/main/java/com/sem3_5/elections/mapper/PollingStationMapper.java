package com.sem3_5.elections.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.sem3_5.elections.dto.PollingStationResponse;
import com.sem3_5.elections.model.PollingStation;

/**
 * Mapper that converts between PollingStation JPA entities and their DTOs.
 */
/**
 * Mapper that converts between PollingStation JPA entities and their DTOs.
 */
@Mapper(componentModel = "spring")
public interface PollingStationMapper {

    @Mapping(target = "electionId", source = "election.id")
    @Mapping(source = "municipality.id", target = "municipalityId")
    PollingStationResponse toResponse(PollingStation pollingStation);

    List<PollingStationResponse> toResponseList(List<PollingStation> pollingStations);
}
