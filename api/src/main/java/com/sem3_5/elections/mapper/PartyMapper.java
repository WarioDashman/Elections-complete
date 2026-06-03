package com.sem3_5.elections.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.sem3_5.elections.dto.PartyResponse;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.service.WikidataPartyInfo;

/**
 * Mapper that converts between Party JPA entities and their DTOs.
 * Wikidata fields are now stored directly on the Party model and mapped automatically.
 * The {@link #toEnrichedResponse} fallback is kept for backwards compatibility with
 * the Wikidata service enrichment flow.
 */
@Mapper(componentModel = "spring")
public interface PartyMapper {

    @Mapping(target = "electionId", source = "election.id")
    @Mapping(target = "ideologies", source = "ideologies")
    PartyResponse toResponse(Party party);

    List<PartyResponse> toResponseList(List<Party> parties);

    /**
     * Builds a response by merging model data with a {@link WikidataPartyInfo}.
     * Model fields take precedence — Wikidata info is used as fallback for any
     * fields not yet populated in the database.
     */
    default PartyResponse toEnrichedResponse(Party party, WikidataPartyInfo info) {
        return PartyResponse.builder()
                .id(party.getId())
                .name(party.getName())
                .affiliationId(party.getAffiliationId())
                .electionId(party.getElection() != null ? party.getElection().getId() : null)
                .elected(party.isElected())
                .nationalVotes(party.getNationalVotes())
                .logoUrl(party.getLogoUrl()             != null ? party.getLogoUrl()             : info.logoUrl())
                .websiteUrl(party.getWebsiteUrl()       != null ? party.getWebsiteUrl()           : info.websiteUrl())
                .description(party.getDescription()     != null ? party.getDescription()          : info.description())
                .ideologies(!party.getIdeologies().isEmpty() ? party.getIdeologies()              : info.ideologies())
                .politicalPosition(party.getPoliticalPosition() != null ? party.getPoliticalPosition() : info.politicalPosition())
                .foundingYear(party.getFoundingYear()   != null ? party.getFoundingYear()         : info.foundingYear())
                .leader(party.getLeader()               != null ? party.getLeader()               : info.leader())
                .headquarters(party.getHeadquarters()   != null ? party.getHeadquarters()         : info.headquarters())
                .historyText(party.getHistoryText()     != null ? party.getHistoryText()          : info.historyText())
                .wikipediaUrl(party.getWikipediaUrl()   != null ? party.getWikipediaUrl()         : info.wikipediaUrl())
                .build();
    }
}
