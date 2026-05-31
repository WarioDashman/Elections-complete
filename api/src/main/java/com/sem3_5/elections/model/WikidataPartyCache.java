package com.sem3_5.elections.model;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sem3_5.elections.service.WikidataPartyInfo;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * JPA entity caching Wikidata information for a party.
 */
/**
 * JPA entity representing a WikidataPartyCache in the domain model.
 */
@Entity
@Table(name = "wikidata_party_cache")
@Getter
@Setter
@NoArgsConstructor
public class WikidataPartyCache {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final TypeReference<List<String>> LIST_TYPE = new TypeReference<>() {};

    @Id
    @Column(length = 255)
    private String nameKey;

    @Column(length = 512)
    private String logoUrl;

    @Column(length = 512)
    private String websiteUrl;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String ideologiesJson;

    @Column(length = 255)
    private String politicalPosition;

    private Integer foundingYear;

    @Column(length = 255)
    private String leader;

    @Column(length = 255)
    private String headquarters;

    @Column(length = 512)
    private String wikipediaTitle;

    @Column(columnDefinition = "LONGTEXT")
    private String historyText;

    @Column(length = 512)
    private String wikipediaUrl;

    private boolean wikidataFetched;
    private boolean wikipediaFetched;

    public static WikidataPartyCache fromInfo(String nameKey, WikidataPartyInfo info, boolean wikipediaFetched) {
        WikidataPartyCache entity = new WikidataPartyCache();
        entity.nameKey = nameKey;
        entity.logoUrl = info.logoUrl();
        entity.websiteUrl = info.websiteUrl();
        entity.description = info.description();
        entity.ideologiesJson = serializeList(info.ideologies());
        entity.politicalPosition = info.politicalPosition();
        entity.foundingYear = info.foundingYear();
        entity.leader = info.leader();
        entity.headquarters = info.headquarters();
        entity.wikipediaTitle = info.wikipediaTitle();
        entity.historyText = info.historyText();
        entity.wikipediaUrl = info.wikipediaUrl();
        entity.wikidataFetched = true;
        entity.wikipediaFetched = wikipediaFetched;
        return entity;
    }

    public WikidataPartyInfo toInfo() {
        return new WikidataPartyInfo(
                logoUrl, websiteUrl, description,
                deserializeList(ideologiesJson),
                politicalPosition, foundingYear,
                leader, headquarters, wikipediaTitle,
                historyText, wikipediaUrl
        );
    }

    private static String serializeList(List<String> list) {
        try {
            return MAPPER.writeValueAsString(list == null ? List.of() : list);
        } catch (Exception e) {
            return "[]";
        }
    }

    private static List<String> deserializeList(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            return MAPPER.readValue(json, LIST_TYPE);
        } catch (Exception e) {
            return List.of();
        }
    }
}
