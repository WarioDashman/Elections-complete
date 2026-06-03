package com.sem3_5.elections.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * JPA entity representing a candidate in a Dutch election.
 */
@Entity
@Table(name = "candidates", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"election_id", "party_id", "list_position"})
})
@NoArgsConstructor
@Getter
@Setter
public class Candidate {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final TypeReference<List<String>> LIST_TYPE = new TypeReference<>() {};

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "election_id")
    private Election election;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "party_id")
    private Party party;

    private Long listPosition;
    private String initials;
    private String firstName;
    private String namePrefix;   // tussenvoegsel, e.g. "van", "de", "van der"
    private String lastName;
    private String gender;
    private String locality;
    private boolean elected;
    private Long ranking;
    private String shortCode;
    private Long nationalVotes;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "birth_date", length = 30)
    private String birthDate;

    @Column(name = "birth_place", length = 255)
    private String birthPlace;

    @Column(length = 255)
    private String nationality;

    @Column(name = "wikidata_party", length = 255)
    private String wikidataParty;

    @Column(name = "party_start_year", length = 10)
    private String partyStartYear;

    @Column(name = "occupations_json", columnDefinition = "TEXT")
    private String occupationsJson;

    @Column(name = "positions_held_json", columnDefinition = "TEXT")
    private String positionsHeldJson;

    @Column(name = "image_url", length = 512)
    private String imageUrl;

    @Column(name = "wikipedia_title", length = 512)
    private String wikipediaTitle;

    @Column(name = "educated_at_json", columnDefinition = "TEXT")
    private String educatedAtJson;

    @Column(name = "twitter_handle", length = 255)
    private String twitterHandle;

    @Column(name = "notable_works_json", columnDefinition = "TEXT")
    private String notableWorksJson;

    @Column(name = "awards_json", columnDefinition = "TEXT")
    private String awardsJson;

    @Column(length = 255)
    private String spouse;

    @Column(name = "languages_json", columnDefinition = "TEXT")
    private String languagesJson;

    @Column(length = 255)
    private String religion;

    @Column(length = 255)
    private String ethnicity;

    @Column(length = 50)
    private String height;

    @Column(length = 255)
    private String nickname;

    public List<String> getOccupations()    { return deserializeList(occupationsJson); }
    public List<String> getPositionsHeld()  { return deserializeList(positionsHeldJson); }
    public List<String> getEducatedAt()     { return deserializeList(educatedAtJson); }
    public List<String> getNotableWorks()   { return deserializeList(notableWorksJson); }
    public List<String> getAwards()         { return deserializeList(awardsJson); }
    public List<String> getLanguages()      { return deserializeList(languagesJson); }

    public void setOccupations(List<String> v)   { this.occupationsJson   = serializeList(v); }
    public void setPositionsHeld(List<String> v) { this.positionsHeldJson = serializeList(v); }
    public void setEducatedAt(List<String> v)    { this.educatedAtJson    = serializeList(v); }
    public void setNotableWorks(List<String> v)  { this.notableWorksJson  = serializeList(v); }
    public void setAwards(List<String> v)        { this.awardsJson        = serializeList(v); }
    public void setLanguages(List<String> v)     { this.languagesJson     = serializeList(v); }

    @JsonIgnore
    @OneToMany(mappedBy = "candidate", fetch = FetchType.LAZY)
    private List<Votes> votes = new ArrayList<>();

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
