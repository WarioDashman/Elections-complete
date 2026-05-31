package com.sem3_5.elections.controller;

import com.sem3_5.elections.api.ConstituencyController;
import com.sem3_5.elections.dto.ConstituencyResponse;
import com.sem3_5.elections.mapper.ConstituencyMapper;
import com.sem3_5.elections.model.Constituency;
import com.sem3_5.elections.service.ConstituencyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ConstituencyController.class)
@AutoConfigureMockMvc(addFilters = false) // belangrijk als security aanwezig is
class ConstituencyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ConstituencyService constituencyService;

    @MockitoBean
    private ConstituencyMapper constituencyMapper;

    @Test
    void shouldReturnAllConstituencies() throws Exception {

        Constituency c = new Constituency();
        c.setId(1L);
        c.setName("Amsterdam");

        ConstituencyResponse r = ConstituencyResponse.builder()
                .id(1L)
                .name("Amsterdam")
                .build();

        when(constituencyService.getAllConstituencies()).thenReturn(List.of(c));
        when(constituencyMapper.toResponseList(List.of(c))).thenReturn(List.of(r));

        mockMvc.perform(get("/constituencies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Amsterdam"));

        verify(constituencyService, times(1)).getAllConstituencies();
        verify(constituencyMapper, times(1)).toResponseList(List.of(c));
    }

    @Test
    void shouldReturnConstituencyById() throws Exception {

        Constituency c = new Constituency();
        c.setId(1L);
        c.setName("Amsterdam");

        ConstituencyResponse r = ConstituencyResponse.builder()
                .id(1L)
                .name("Amsterdam")
                .build();

        when(constituencyService.getConstituencyById(1L)).thenReturn(c);
        when(constituencyMapper.toResponse(c)).thenReturn(r);

        mockMvc.perform(get("/constituencies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Amsterdam"));

        verify(constituencyService).getConstituencyById(1L);
    }

    @Test
    void shouldReturn404WhenConstituencyNotFound() throws Exception {

        when(constituencyService.getConstituencyById(999L))
                .thenReturn(null);

        mockMvc.perform(get("/constituencies/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn400WhenElectionIdInvalid() throws Exception {

        mockMvc.perform(get("/constituencies/election/INVALID"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnConstituenciesByElectionId() throws Exception {

        Constituency c = new Constituency();
        c.setId(1L);
        c.setName("Amsterdam");

        ConstituencyResponse r = ConstituencyResponse.builder()
                .id(1L)
                .name("Amsterdam")
                .build();

        when(constituencyService.getByElectionId("TK2023"))
                .thenReturn(List.of(c));

        when(constituencyMapper.toResponseList(List.of(c)))
                .thenReturn(List.of(r));

        mockMvc.perform(get("/constituencies/election/TK2023"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Amsterdam"));

        verify(constituencyService).getByElectionId("TK2023");
    }
}