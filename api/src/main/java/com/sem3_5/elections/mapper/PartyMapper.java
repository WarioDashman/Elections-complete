package com.sem3_5.elections.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.sem3_5.elections.dto.PartyResponse;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.service.WikidataPartyInfo;

@Mapper(componentModel = "spring")
public interface PartyMapper {

    @Mapping(target = "logoUrl", ignore = true)
    @Mapping(target = "websiteUrl", ignore = true)
    @Mapping(target = "description", ignore = true)
    PartyResponse toResponse(Party party);

    List<PartyResponse> toResponseList(List<Party> parties);

    default PartyResponse toEnrichedResponse(Party party, WikidataPartyInfo info) {
        return PartyResponse.builder()
                .id(party.getId())
                .name(party.getName())
                .affiliationId(party.getAffiliationId())
                .electionId(party.getElectionId())
                .elected(party.isElected())
                .logoUrl(info.logoUrl())
                .websiteUrl(info.websiteUrl())
                .description(info.description())
                .build();
    }
}
