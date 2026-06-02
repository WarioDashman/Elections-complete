//package com.sem3_5.elections.controller;
//
//import com.sem3_5.elections.api.ConstituencyController;
//import com.sem3_5.elections.dto.ConstituencyResponse;
//import com.sem3_5.elections.mapper.ConstituencyMapper;
//import com.sem3_5.elections.model.Constituency;
//import com.sem3_5.elections.service.ConstituencyService;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
//import org.springframework.test.context.bean.override.mockito.MockitoBean;
//import org.springframework.test.web.servlet.MockMvc;
//
//import java.util.List;
//
//import static org.mockito.Mockito.verify;
//import static org.mockito.Mockito.when;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//@WebMvcTest(ConstituencyController.class)
//class ConstituencyControllerTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @MockitoBean
//    private ConstituencyService constituencyService;
//
//    @MockitoBean
//    private ConstituencyMapper constituencyMapper;
//
//    @Test
//    void shouldReturn404WhenConstituencyNotFound() throws Exception {
//        when(constituencyService.getConstituencyById(999L))
//                .thenReturn(null);
//
//        mockMvc.perform(get("/constituencies/999"))
//                .andExpect(status().isNotFound());
//    }
//
//    @Test
//    void shouldReturnAllConstituencies() throws Exception {
//        Constituency constituency = new Constituency();
//        constituency.setId(1L);
//
//        ConstituencyResponse response = ConstituencyResponse.builder()
//                .id(1L)
//                .name("Amsterdam")
//                .build();
//
//        when(constituencyService.getAllConstituencies()).thenReturn(List.of(constituency));
//        when(constituencyMapper.toResponseList(List.of(constituency)))
//                .thenReturn(List.of(response));
//
//        mockMvc.perform(get("/constituencies"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$[0].id").value(1));
//
//        verify(constituencyService).getAllConstituencies();
//        verify(constituencyMapper).toResponseList(List.of(constituency));
//    }
//
//    @Test
//    void shouldReturnConstituencyById() throws Exception {
//        Constituency constituency = new Constituency();
//        constituency.setId(1L);
//
//        ConstituencyResponse response = ConstituencyResponse.builder()
//                .id(1L)
//                .name("Amsterdam")
//                .build();
//
//        when(constituencyService.getConstituencyById(1L)).thenReturn(constituency);
//        when(constituencyMapper.toResponse(constituency)).thenReturn(response);
//
//        mockMvc.perform(get("/constituencies/1"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.id").value(1));
//
//        verify(constituencyService).getConstituencyById(1L);
//    }
//
//    @Test
//    void shouldReturnConstituenciesByElectionId() throws Exception {
//        Constituency constituency = new Constituency();
//        constituency.setId(1L);
//
//        ConstituencyResponse response = ConstituencyResponse.builder()
//                .id(1L)
//                .name("Amsterdam")
//                .build();
//
//        when(constituencyService.getByElectionId("EL001"))
//                .thenReturn(List.of(constituency));
//        when(constituencyMapper.toResponse(constituency))
//                .thenReturn(response);
//
//        mockMvc.perform(get("/constituencies/election/EL001"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$[0].id").value(1));
//
//        verify(constituencyService).getByElectionId("EL001");
//        verify(constituencyMapper).toResponse(constituency);
//    }
//
//}