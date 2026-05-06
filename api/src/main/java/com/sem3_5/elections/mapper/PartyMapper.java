package com.sem3_5.elections.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.sem3_5.elections.dto.PartyResponse;
import com.sem3_5.elections.model.Party;

@Mapper(componentModel = "spring")
public interface PartyMapper {

    PartyResponse toResponse(Party party);
    List<PartyResponse> toResponseList(List<Party> parties);
}
