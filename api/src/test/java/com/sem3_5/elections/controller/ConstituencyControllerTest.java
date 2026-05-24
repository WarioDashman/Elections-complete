package com.sem3_5.elections.controller;

import com.sem3_5.elections.api.ConstituencyController;
import com.sem3_5.elections.model.Constituency;
import com.sem3_5.elections.service.ConstituencyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ConstituencyController.class)
class ConstituencyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ConstituencyService constituencyService;

    @Test
    void shouldReturnConstituenciesAsJson() throws Exception {
        Constituency c1 = new Constituency();
        c1.setId(1L);
        c1.setElectionId("TK2023");

        Constituency c2 = new Constituency();
        c2.setId(2L);
        c2.setElectionId("TK2023");

        when(constituencyService.getAllConstituencies())
                .thenReturn(List.of(c1, c2));

        mockMvc.perform(get("/constituencies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].electionId").value("TK2023"));
    }


    @Test
    void shouldReturn404WhenConstituencyNotFound() throws Exception {
        when(constituencyService.getConstituencyById(999L))
                .thenReturn(null);

        mockMvc.perform(get("/constituencies/999"))
                .andExpect(status().isNotFound());
    }

}