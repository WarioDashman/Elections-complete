package com.sem3_5.elections.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sem3_5.elections.dto.CandidateDetailResponse;
import com.sem3_5.elections.dto.CandidateResponse;
import com.sem3_5.elections.mapper.CandidateMapper;
import com.sem3_5.elections.model.Candidate;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.repository.CandidateRepository;
import com.sem3_5.elections.service.CandidateService;
import com.sem3_5.elections.service.WikidataCandidateInfo;
import com.sem3_5.elections.service.WikidataService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for CandidateController
 * Tests cover:
 * - Happy path scenarios (successful conditions)
 * - Unhappy path scenarios (error conditions)
 * - Edge cases (null values, empty lists, invalid inputs)
 * - Mocking of service and mapper layers
 */
@DisplayName("Candidate Controller Tests")
@WebMvcTest(CandidateController.class)
class CandidateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CandidateMapper candidateMapper;

    @MockitoBean
    private CandidateService candidateService;

    @MockitoBean
    private CandidateRepository candidateRepository;

    @MockitoBean
    private WikidataService wikidataService;

    private Candidate testCandidate;
    private Party testParty;
    private CandidateResponse testCandidateResponse;

    @BeforeEach
    void setUp() {
        // Setup test data
        Election testElection = new Election("TK2023-Partial");

        testParty = new Party();
        testParty.setId(1L);
        testParty.setName("VVD");
        testParty.setElected(true);
        testParty.setElection(testElection);
        testParty.setNationalVotes(1500000L);

        testCandidate = new Candidate();
        testCandidate.setId(1L);
        testCandidate.setElection(testElection);
        testCandidate.setParty(testParty);
        testCandidate.setFirstName("Jan");
        testCandidate.setLastName("Pieterse");
        testCandidate.setInitials("J.P.");
        testCandidate.setGender("male");
        testCandidate.setLocality("Amsterdam");
        testCandidate.setListPosition(1L);
        testCandidate.setElected(true);
        testCandidate.setRanking(2L);
        testCandidate.setShortCode("JP001");
        testCandidate.setNationalVotes(45231L);

        testCandidateResponse = CandidateResponse.builder()
                .id(1L)
                .electionId("TK2023-Partial")
                .partyName("VVD")
                .firstName("Jan")
                .lastName("Pieterse")
                .initials("J.P.")
                .gender("male")
                .locality("Amsterdam")
                .listPosition(1L)
                .elected(true)
                .ranking(2L)
                .shortCode("JP001")
                .nationalVotes(45231L)
                .build();
    }

    @Nested
    @DisplayName("GET /elections/{electionId}/candidates")
    class GetAllCandidatesTests {

        @Test
        @DisplayName("Should return all candidates successfully (Happy path)")
        void getAllCandidates_Success() throws Exception {
            // Arrange
            Candidate candidate2 = new Candidate();
            candidate2.setId(2L);
            candidate2.setFirstName("Maria");
            candidate2.setLastName("Jansen");
            candidate2.setParty(testParty);

            List<Candidate> candidates = Arrays.asList(testCandidate, candidate2);
            List<CandidateResponse> responses = Arrays.asList(testCandidateResponse,
                    CandidateResponse.builder().id(2L).firstName("Maria").lastName("Jansen").partyName("VVD").build());

            when(candidateService.getAllCandidates()).thenReturn(candidates);
            when(candidateMapper.toResponseList(candidates)).thenReturn(responses);

            // Act & Assert
            mockMvc.perform(get("/elections/TK2023/candidates")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].id").value(1))
                    .andExpect(jsonPath("$[0].firstName").value("Jan"))
                    .andExpect(jsonPath("$[0].lastName").value("Pieterse"))
                    .andExpect(jsonPath("$[0].elected").value(true))
                    .andExpect(jsonPath("$[1].id").value(2))
                    .andExpect(jsonPath("$[1].firstName").value("Maria"));

            verify(candidateService, times(1)).getAllCandidates();
            verify(candidateMapper, times(1)).toResponseList(candidates);
        }

        @Test
        @DisplayName("Should return empty list when no candidates exist (Happy path - edge case)")
        void getAllCandidates_EmptyList() throws Exception {
            // Arrange
            when(candidateService.getAllCandidates()).thenReturn(Collections.emptyList());
            when(candidateMapper.toResponseList(Collections.emptyList())).thenReturn(Collections.emptyList());

            // Act & Assert
            mockMvc.perform(get("/elections/TK2023/candidates")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));

            verify(candidateService, times(1)).getAllCandidates();
        }

        @Test
        @DisplayName("Should handle null party gracefully (Edge case)")
        void getAllCandidates_CandidateWithoutParty() throws Exception {
            // Arrange
            Candidate candidateNoParty = new Candidate();
            candidateNoParty.setId(3L);
            candidateNoParty.setFirstName("Orphan");
            candidateNoParty.setLastName("Candidate");
            candidateNoParty.setParty(null);

            List<Candidate> candidates = Arrays.asList(testCandidate, candidateNoParty);

            CandidateResponse responseNoParty = CandidateResponse.builder()
                    .id(3L)
                    .firstName("Orphan")
                    .lastName("Candidate")
                    .partyName(null)
                    .build();

            List<CandidateResponse> responses = Arrays.asList(testCandidateResponse, responseNoParty);

            when(candidateService.getAllCandidates()).thenReturn(candidates);
            when(candidateMapper.toResponseList(candidates)).thenReturn(responses);

            // Act & Assert
            mockMvc.perform(get("/elections/TK2023/candidates"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[1].partyName").isEmpty());
        }
    }

    @Nested
    @DisplayName("GET /elections/{electionId}/candidates/{candidateId}")
    class GetCandidateDetailTests {

        @Test
        @DisplayName("Should return candidate detail with Wikidata enrichment (Happy path)")
        void getCandidateDetail_Success() throws Exception {
            // Arrange
            WikidataCandidateInfo wikidataInfo = new WikidataCandidateInfo(
                    "Dutch politician and businessman",
                    ("1965-05-15"),
                    "Amsterdam",
                    "Dutch",
                    "VVD",
                    "2010",
                    Arrays.asList("Journalist", "Politician"),
                    Arrays.asList("Minister of Finance"),
                    "https://upload.wikimedia.org/wikipedia/commons/...",
                    "Jan Pieterse",
                    Arrays.asList("University of Amsterdam"),
                    "@janpieterse",
                    Arrays.asList("Book: Dutch Politics"),
                    Arrays.asList("Order of Orange-Nassau"),
                    "Unknown",
                    Arrays.asList("Dutch", "English"),
                    "No Details",
                    "No Details",
                    "No Details",
                    "JP"
            );

            when(candidateService.getCandidateById(1L)).thenReturn(testCandidate);
            when(wikidataService.getCandidateInfo("Jan", "Pieterse"))
                    .thenReturn(wikidataInfo);

            CandidateDetailResponse expectedResponse = CandidateDetailResponse.builder()
                    .id(1L)
                    .electionId("TK2023-Partial")
                    .listPosition(1L)
                    .partyName("VVD")
                    .firstName("Jan")
                    .lastName("Pieterse")
                    .initials("J.P.")
                    .gender("male")
                    .locality("Amsterdam")
                    .elected(true)
                    .ranking(2L)
                    .shortCode("JP001")
                    .nationalVotes(45231L)
                    .description("Dutch politician and businessman")
                    .birthDate("1965-05-15")
                    .birthPlace("Amsterdam")
                    .nationality("Dutch")
                    .wikidataParty("VVD")
                    .partyStartYear("2010")
                    .occupations(Arrays.asList("Journalist", "Politician"))
                    .positionsHeld(Arrays.asList("Minister of Finance"))
                    .imageUrl("https://upload.wikimedia.org/wikipedia/commons/...")
                    .wikipediaTitle("Jan Pieterse")
                    .educatedAt(Arrays.asList("University of Amsterdam"))
                    .twitterHandle("@janpieterse")
                    .notableWorks(Arrays.asList("Book: Dutch Politics"))
                    .awards(Arrays.asList("Order of Orange-Nassau"))
                    .spouse("Unknown")
                    .languages(Arrays.asList("Dutch", "English"))
                    .religion("No Details")
                    .ethnicity("No Details")
                    .height("No Details")
                    .nickname("JP")
                    .build();

            // Act & Assert
            mockMvc.perform(get("/elections/TK2023/candidates/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.firstName").value("Jan"))
                    .andExpect(jsonPath("$.lastName").value("Pieterse"))
                    .andExpect(jsonPath("$.description").value("Dutch politician and businessman"))
                    .andExpect(jsonPath("$.birthPlace").value("Amsterdam"))
                    .andExpect(jsonPath("$.occupations.length()").value(2));

            verify(candidateService, times(1)).getCandidateById(1L);
            verify(wikidataService, times(1)).getCandidateInfo("Jan", "Pieterse");
        }

        @Test
        @DisplayName("Should return 4xx when candidate not found (Unhappy path)")
        void getCandidateDetail_NotFound() throws Exception {
            // Arrange
            when(candidateService.getCandidateById(999L)).thenReturn(null);

            // Act & Assert
            mockMvc.perform(get("/elections/TK2023/candidates/999"))
                    .andExpect(status().is4xxClientError());

            verify(candidateService, times(1)).getCandidateById(999L);
            verify(wikidataService, times(0)).getCandidateInfo(anyString(), anyString());
        }

        @Test
        @DisplayName("Should handle missing Wikidata gracefully (Edge case)")
        void getCandidateDetail_WikidataUnavailable() throws Exception {
            // Arrange
            WikidataCandidateInfo emptyWikidata = new WikidataCandidateInfo(
                    null, null, null, null, null, null,
                    Collections.emptyList(), Collections.emptyList(),
                    null, null, Collections.emptyList(), null,
                    Collections.emptyList(), Collections.emptyList(),
                    null, Collections.emptyList(), null, null, null, null
            );

            when(candidateService.getCandidateById(1L)).thenReturn(testCandidate);
            when(wikidataService.getCandidateInfo("Jan", "Pieterse"))
                    .thenReturn(emptyWikidata);

            // Act & Assert
            mockMvc.perform(get("/elections/TK2023/candidates/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.description").isEmpty());

            verify(candidateService, times(1)).getCandidateById(1L);
        }
    }

    @Nested
    @DisplayName("GET /elections/{electionId}/parties/{partyId}/candidates")
    class GetCandidatesByPartyTests {

        @Test
        @DisplayName("Should return candidates for party successfully (Happy path)")
        void getCandidates_ByParty_Success() throws Exception {
            // Arrange
            Candidate candidate2 = new Candidate();
            candidate2.setId(2L);
            candidate2.setFirstName("Maria");
            candidate2.setLastName("Jansen");
            candidate2.setParty(testParty);
            candidate2.setListPosition(2L);

            List<Candidate> candidates = Arrays.asList(testCandidate, candidate2);
            CandidateResponse response2 = CandidateResponse.builder()
                    .id(2L)
                    .firstName("Maria")
                    .lastName("Jansen")
                    .partyName("VVD")
                    .listPosition(2L)
                    .build();

            List<CandidateResponse> responses = Arrays.asList(testCandidateResponse, response2);

            when(candidateRepository.findByElectionIdAndPartyName("TK2023-Partial", "VVD"))
                    .thenReturn(candidates);
            when(candidateMapper.toResponseList(candidates)).thenReturn(responses);

            // Act & Assert
            mockMvc.perform(get("/elections/TK2023/parties/VVD/candidates"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].partyName").value("VVD"))
                    .andExpect(jsonPath("$[1].partyName").value("VVD"));

            verify(candidateRepository, times(1)).findByElectionIdAndPartyName("TK2023-Partial", "VVD");
        }

        @Test
        @DisplayName("Should return empty list for party with no candidates (Happy path - edge case)")
        void getCandidates_ByParty_NoResults() throws Exception {
            // Arrange
            when(candidateRepository.findByElectionIdAndPartyName("TK2023-Partial", "NONEXISTENT"))
                    .thenReturn(Collections.emptyList());
            when(candidateMapper.toResponseList(Collections.emptyList()))
                    .thenReturn(Collections.emptyList());

            // Act & Assert
            mockMvc.perform(get("/elections/TK2023/parties/NONEXISTENT/candidates"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));

            verify(candidateRepository, times(1)).findByElectionIdAndPartyName("TK2023-Partial", "NONEXISTENT");
        }

        @Test
        @DisplayName("Should filter by correct election and party (Data integrity test)")
        void getCandidates_ByParty_CorrectFiltering() throws Exception {
            // Arrange
            Candidate otherElectionCandidate = new Candidate();
            otherElectionCandidate.setId(5L);
            otherElectionCandidate.setFirstName("Other");
            otherElectionCandidate.setElection(new Election("TK2021"));  // Different election

            // Should only return TK2023 candidates
            List<Candidate> candidates = Arrays.asList(testCandidate);
            when(candidateRepository.findByElectionIdAndPartyName("TK2023-Partial", "VVD"))
                    .thenReturn(candidates);
            when(candidateMapper.toResponseList(candidates))
                    .thenReturn(Arrays.asList(testCandidateResponse));

            // Act & Assert
            mockMvc.perform(get("/elections/TK2023/parties/VVD/candidates"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].electionId").value("TK2023-Partial"));

            // Verify correct parameters were passed
            verify(candidateRepository, times(1)).findByElectionIdAndPartyName("TK2023-Partial", "VVD");
        }
    }

    @Nested
    @DisplayName("Error Handling Tests")
    class ErrorHandlingTests {

        @Test
        @DisplayName("Should properly map exception to HTTP response (Unhappy path)")
        void exceptionHandling_ResourceNotFound() throws Exception {
            // Arrange
            when(candidateService.getCandidateById(999L))
                    .thenReturn(null);

            // Act & Assert
            mockMvc.perform(get("/elections/TK2023/candidates/999"))
                    .andExpect(status().is4xxClientError());
        }

        @Test
        @DisplayName("Should return 400 when candidate ID is not a valid number (Validation test)")
        void validation_InvalidCandidateId() throws Exception {
            // candidateId is typed as Long; a non-numeric value causes Spring to return 400
            mockMvc.perform(get("/elections/TK2023/candidates/not-a-number"))
                    .andExpect(status().isBadRequest());
        }
    }
}

