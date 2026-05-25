package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.PartyResponse;
import com.sem3_5.elections.mapper.PartyMapper;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.service.IPartyService;
import com.sem3_5.elections.service.WikidataPartyInfo;
import com.sem3_5.elections.service.WikidataService;



import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PartyController.class)
class PartyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IPartyService partyService;

    @MockitoBean
    private PartyMapper partyMapper;

    @MockitoBean
    private WikidataService wikidataService;

    @Test
    void shouldReturnAllParties() throws Exception {

        Party party = new Party();
        party.setName("GroenLinks");

        WikidataPartyInfo wikiInfo = new WikidataPartyInfo(
        "https://example.com/logo.png",
        "https://groenlinks.nl",
        "Dutch political party",
        List.of("Green politics", "Progressivism"),
        "Left-wing",
        1989,
        "Jesse Klaver",
        "Utrecht",
        "GroenLinks",
        "https://example.com/groenlinks-biography.png",
        "https://en.wikipedia.org/wiki/GroenLinks"
);

        PartyResponse response = PartyResponse.builder()
                .name("GroenLinks")
                .description("Dutch political party")
                .build();

        when(partyService.getAllParties("2025"))
                .thenReturn(List.of(party));

        when(wikidataService.getPartyInfo("GroenLinks"))
                .thenReturn(wikiInfo);

        when(partyMapper.toEnrichedResponse(party, wikiInfo))
                .thenReturn(response);

        mockMvc.perform(get("/parties/2025")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("GroenLinks"))
                .andExpect(jsonPath("$[0].description")
                        .value("Dutch political party"));
    }

    @Test
    void shouldReturnSingleParty() throws Exception {

        Party party = new Party();
        party.setName("D66");

        WikidataPartyInfo wikiInfo = new WikidataPartyInfo(
                "https://example.com/d66.png",
                "https://d66.nl",
                "Political party in the Netherlands",
                List.of("Social liberalism", "Progressivism"),
                "Centre",
                1966,
                "Rob Jetten",
                "The Hague",
                "Democrats 66",
                "https://example.com/d66-biography.png",
                "https://en.wikipedia.org/wiki/D66"
        );

        PartyResponse response = PartyResponse.builder()
                .name("D66")
                .description("Political party in the Netherlands")
                .build();

        when(partyService.getPartyById("2025", "D66"))
                .thenReturn(Optional.of(party));

        when(wikidataService.getPartyInfo("D66"))
                .thenReturn(wikiInfo);

        when(partyMapper.toEnrichedResponse(party, wikiInfo))
                .thenReturn(response);

        mockMvc.perform(get("/parties/2025/D66")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("D66"))
                .andExpect(jsonPath("$.description")
                        .value("Political party in the Netherlands"));
    }

    @Test
    void shouldReturn404WhenPartyNotFound() throws Exception {

        when(partyService.getPartyById("2025", "UnknownParty"))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/parties/2025/UnknownParty")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}