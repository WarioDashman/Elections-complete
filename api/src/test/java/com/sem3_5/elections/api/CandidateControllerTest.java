package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.CandidateResponse;
import com.sem3_5.elections.mapper.CandidateMapper;
import com.sem3_5.elections.model.Candidate;
import com.sem3_5.elections.repository.CandidateRepository;
import com.sem3_5.elections.service.CandidateWikidataService;
import com.sem3_5.elections.service.ICandidateService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CandidateController.class)
class CandidateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CandidateMapper candidateMapper;

    @MockitoBean
    private ICandidateService candidateService;

    @MockitoBean
    private CandidateRepository candidateRepository;

    @MockitoBean
    private CandidateWikidataService candidateWikidataService;

    @Test
    void shouldReturnAllCandidates() throws Exception {

        Candidate candidate = new Candidate();
        candidate.setId(1L);
        candidate.setFirstName("Meshano");
        candidate.setLastName("Fransman");

        CandidateResponse response = CandidateResponse.builder()
                .id(1L)
                .firstName("Meshano")
                .lastName("Fransman")
                .build();

        when(candidateService.getAllCandidates())
                .thenReturn(List.of(candidate));

        when(candidateMapper.toResponseList(List.of(candidate)))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/elections/test-election/candidates")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].firstName").value("Meshano"))
                .andExpect(jsonPath("$[0].lastName").value("Fransman"));
    }
}