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

import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Controller tests for {@link ConstituencyController}.
 *
 * Verifies that constituency endpoints return the expected
 * HTTP status codes and JSON responses.
 */
@WebMvcTest(ConstituencyController.class)
@AutoConfigureMockMvc(addFilters = false) // belangrijk als security aanwezig is
class ConstituencyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ConstituencyService constituencyService;

    @MockitoBean
    private ConstituencyMapper constituencyMapper;


    /**
     * Returns all constituencies as a JSON array.
     *
     * @throws Exception when the request fails
     */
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

    /**
     * Returns a single constituency when a valid ID is provided.
     *
     * @throws Exception when the request fails
     */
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

    /**
     * Returns HTTP 404 when the requested constituency does not exist.
     *
     * @throws Exception when the request fails
     */
    @Test
    void shouldReturn404WhenConstituencyNotFound() throws Exception {

        when(constituencyService.getConstituencyById(999L))
                .thenReturn(null);

        mockMvc.perform(get("/constituencies/999"))
                .andExpect(status().isNotFound());
    }

    /**
     * Returns HTTP 400 when an invalid election ID is supplied.
     *
     * @throws Exception when the request fails
     */
    @Test
    void shouldReturn400WhenElectionIdInvalid() throws Exception {

        mockMvc.perform(get("/constituencies/election/INVALID"))
                .andExpect(status().isBadRequest());
    }

    /**
     * Returns all constituencies belonging to the specified election.
     *
     * @throws Exception when the request fails
     */
    @Test
    void shouldReturnConstituenciesByElectionId() throws Exception {

        Constituency c = new Constituency();
        c.setId(1L);
        c.setName("Amsterdam");

        ConstituencyResponse r = ConstituencyResponse.builder()
                .id(1L)
                .name("Amsterdam")
                .build();

        when(constituencyService.getByElectionId(eq("TK2023"), any(Pageable.class)))
                .thenReturn(List.of(c));

        when(constituencyMapper.toResponseList(List.of(c)))
                .thenReturn(List.of(r));

        mockMvc.perform(get("/constituencies/election/TK2023"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Amsterdam"));

        verify(constituencyService).getByElectionId(eq("TK2023"), any(Pageable.class));
    }
}