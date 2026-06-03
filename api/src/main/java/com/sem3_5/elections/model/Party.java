package com.sem3_5.elections.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * JPA entity representing a political party.
 */
@Entity
@Table(name = "parties", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"election_id", "affiliation_id"})
})
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Party {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final TypeReference<List<String>> LIST_TYPE = new TypeReference<>() {};

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "affiliation_id")
    private Long affiliationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "election_id", nullable = false)
    private Election election;

    @Column(name = "elected", nullable = false)
    private boolean elected;

    @Column(name = "national_votes")
    private Long nationalVotes;

    @Column(name = "logo_url", length = 512)
    private String logoUrl;

    @Column(name = "website_url", length = 512)
    private String websiteUrl;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "ideologies_json", columnDefinition = "TEXT")
    private String ideologiesJson;

    @Column(name = "political_position", length = 255)
    private String politicalPosition;

    @Column(name = "founding_year")
    private Integer foundingYear;

    @Column(length = 255)
    private String leader;

    @Column(length = 255)
    private String headquarters;

    @Column(name = "history_text", columnDefinition = "LONGTEXT")
    private String historyText;

    @Column(name = "wikipedia_url", length = 512)
    private String wikipediaUrl;

    public List<String> getIdeologies() {
        return deserializeList(ideologiesJson);
    }

    public void setIdeologies(List<String> ideologies) {
        this.ideologiesJson = serializeList(ideologies);
    }

    @JsonIgnore
    @OneToMany(mappedBy = "party", fetch = FetchType.LAZY)
    private List<Candidate> candidates = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "party", fetch = FetchType.LAZY)
    private List<Forum> forums = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "party", fetch = FetchType.LAZY)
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
