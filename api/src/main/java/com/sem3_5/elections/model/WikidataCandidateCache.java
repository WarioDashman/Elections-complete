package com.sem3_5.elections.model;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sem3_5.elections.service.WikidataCandidateInfo;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * JPA entity caching Wikidata information for a candidate.
 */
/**
 * JPA entity representing a WikidataCandidateCache in the domain model.
 */
@Entity
@Table(name = "wikidata_candidate_cache")
@Getter
@Setter
@NoArgsConstructor
public class WikidataCandidateCache {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final TypeReference<List<String>> LIST_TYPE = new TypeReference<>() {};

    @Id
    @Column(length = 255)
    private String nameKey;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 30)
    private String birthDate;

    @Column(length = 255)
    private String birthPlace;

    @Column(length = 255)
    private String nationality;

    @Column(length = 255)
    private String party;

    @Column(length = 10)
    private String partyStartYear;

    @Column(columnDefinition = "TEXT")
    private String occupationsJson;

    @Column(columnDefinition = "TEXT")
    private String positionsHeldJson;

    @Column(length = 512)
    private String imageUrl;

    @Column(length = 512)
    private String wikipediaTitle;

    @Column(columnDefinition = "TEXT")
    private String educatedAtJson;

    @Column(length = 255)
    private String twitterHandle;

    @Column(columnDefinition = "TEXT")
    private String notableWorksJson;

    @Column(columnDefinition = "TEXT")
    private String awardsJson;

    @Column(length = 255)
    private String spouse;

    @Column(columnDefinition = "TEXT")
    private String languagesJson;

    @Column(length = 255)
    private String religion;

    @Column(length = 255)
    private String ethnicity;

    @Column(length = 50)
    private String height;

    @Column(length = 255)
    private String nickname;

    public static WikidataCandidateCache fromInfo(String nameKey, WikidataCandidateInfo info) {
        WikidataCandidateCache entity = new WikidataCandidateCache();
        entity.nameKey = nameKey;
        entity.description = info.description();
        entity.birthDate = info.birthDate();
        entity.birthPlace = info.birthPlace();
        entity.nationality = info.nationality();
        entity.party = info.party();
        entity.partyStartYear = info.partyStartYear();
        entity.occupationsJson = serializeList(info.occupations());
        entity.positionsHeldJson = serializeList(info.positionsHeld());
        entity.imageUrl = info.imageUrl();
        entity.wikipediaTitle = info.wikipediaTitle();
        entity.educatedAtJson = serializeList(info.educatedAt());
        entity.twitterHandle = info.twitterHandle();
        entity.notableWorksJson = serializeList(info.notableWorks());
        entity.awardsJson = serializeList(info.awards());
        entity.spouse = info.spouse();
        entity.languagesJson = serializeList(info.languages());
        entity.religion = info.religion();
        entity.ethnicity = info.ethnicity();
        entity.height = info.height();
        entity.nickname = info.nickname();
        return entity;
    }

    public WikidataCandidateInfo toInfo() {
        return new WikidataCandidateInfo(
                description, birthDate, birthPlace, nationality,
                party, partyStartYear,
                deserializeList(occupationsJson),
                deserializeList(positionsHeldJson),
                imageUrl, wikipediaTitle,
                deserializeList(educatedAtJson),
                twitterHandle,
                deserializeList(notableWorksJson),
                deserializeList(awardsJson),
                spouse,
                deserializeList(languagesJson),
                religion, ethnicity, height, nickname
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
