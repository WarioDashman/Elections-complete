package com.sem3_5.elections.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sem3_5.elections.dto.VotingGuideRequest;
import com.sem3_5.elections.model.Question;
import com.sem3_5.elections.service.VotingGuideService;
import com.sem3_5.elections.service.VotingGuideServiceImpl.PartyMatchResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VotingGuideController.class)
class VotingGuideControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private VotingGuideService votingGuideService;

    @Test
    void getQuestions_returnsListOfQuestions() throws Exception {
        Question q1 = new Question(1L, "Moet de AOW-leeftijd omlaag?", "Sociale zekerheid");
        Question q2 = new Question(2L, "Moet Nederland meer asielzoekers opvangen?", "Migratie");
        when(votingGuideService.getQuestions()).thenReturn(List.of(q1, q2));

        mockMvc.perform(get("/voting-guide/questions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].text").value("Moet de AOW-leeftijd omlaag?"))
                .andExpect(jsonPath("$[0].category").value("Sociale zekerheid"))
                .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    void getResults_returnsRankedPartyMatches() throws Exception {
        List<PartyMatchResult> mockResults = List.of(
                new PartyMatchResult("GroenLinks-PvdA", 90),
                new PartyMatchResult("D66", 70),
                new PartyMatchResult("VVD", 30)
        );
        when(votingGuideService.calculateMatches(any(), any())).thenReturn(mockResults);

        VotingGuideRequest request = new VotingGuideRequest(Map.of(1L, "AGREE", 2L, "DISAGREE"), Map.of());

        mockMvc.perform(post("/voting-guide/results")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].partyName").value("GroenLinks-PvdA"))
                .andExpect(jsonPath("$[0].matchPercentage").value(90))
                .andExpect(jsonPath("$[1].partyName").value("D66"))
                .andExpect(jsonPath("$[2].partyName").value("VVD"));
    }

    @Test
    void getResults_withAllSkipped_returnsEmptyList() throws Exception {
        when(votingGuideService.calculateMatches(any(), any())).thenReturn(List.of());

        VotingGuideRequest request = new VotingGuideRequest(Map.of(1L, "SKIP", 2L, "SKIP"), Map.of());

        mockMvc.perform(post("/voting-guide/results")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
