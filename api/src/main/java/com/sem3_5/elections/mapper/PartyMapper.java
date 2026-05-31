package com.sem3_5.elections.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.sem3_5.elections.dto.PartyResponse;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.service.WikidataPartyInfo;

/**
 * A Mapper that is responsible for converting Party entities to PartyResponse DTOs. It uses MapStruct to generate the implementation of the mapping methods. 
 * The toEnrichedResponse method is a custom mapping method that takes a Party entity and a WikidataPartyInfo object and returns a PartyResponse DTO with all the 
 * information from both objects.
 */


/**
 * Mapper that converts between Party JPA entities and their DTOs.
 */
@Mapper(componentModel = "spring")
public interface PartyMapper {

    @Mapping(target = "electionId", source = "election.id")
    @Mapping(target = "logoUrl", ignore = true)
    @Mapping(target = "websiteUrl", ignore = true)
    @Mapping(target = "description", ignore = true)
    @Mapping(target = "ideologies", ignore = true)
    @Mapping(target = "politicalPosition", ignore = true)
    @Mapping(target = "foundingYear", ignore = true)
    @Mapping(target = "leader", ignore = true)
    @Mapping(target = "headquarters", ignore = true)
    @Mapping(target = "historyText", ignore = true)
    @Mapping(target = "wikipediaUrl", ignore = true)
    PartyResponse toResponse(Party party);

    List<PartyResponse> toResponseList(List<Party> parties);

    default PartyResponse toEnrichedResponse(Party party, WikidataPartyInfo info) {
        return PartyResponse.builder()
                .id(party.getId())
                .name(party.getName())
                .affiliationId(party.getAffiliationId())
                .electionId(party.getElection() != null ? party.getElection().getId() : null)
                .elected(party.isElected())
                .nationalVotes(party.getNationalVotes())
                .logoUrl(info.logoUrl())
                .websiteUrl(info.websiteUrl())
                .description(info.description())
                .ideologies(info.ideologies())
                .politicalPosition(info.politicalPosition())
                .foundingYear(info.foundingYear())
                .leader(info.leader())
                .headquarters(info.headquarters())
                .historyText(info.historyText())
                .wikipediaUrl(info.wikipediaUrl())
                .build();
    }
}
