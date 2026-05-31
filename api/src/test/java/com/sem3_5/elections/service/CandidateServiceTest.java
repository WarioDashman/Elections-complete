package com.sem3_5.elections.service;

import com.sem3_5.elections.model.Candidate;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.repository.CandidateRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link CandidateServiceImpl}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CandidateService")
class CandidateServiceTest {

    @Mock
    private CandidateRepository candidateRepository;

    @InjectMocks
    private CandidateServiceImpl candidateService;

    private Candidate sampleCandidate;

    @BeforeEach
    void setUp() {
        sampleCandidate = new Candidate();
        sampleCandidate.setId(1L);
        sampleCandidate.setFirstName("Mark");
        sampleCandidate.setLastName("Rutte");
        sampleCandidate.setElection(new Election("TK2023"));
        sampleCandidate.setListPosition(1L);
        sampleCandidate.setElected(true);
    }

    @Nested
    @DisplayName("getAllCandidates")
    class GetAllCandidates {

        @Test
        @DisplayName("returns all candidates from the repository")
        void returnsAllCandidates() {
            when(candidateRepository.findAll()).thenReturn(List.of(sampleCandidate));

            List<Candidate> result = candidateService.getAllCandidates();

            assertNotNull(result, "result must not be null");
            assertEquals(1, result.size(), "should return one candidate");
            assertEquals("Rutte", result.get(0).getLastName());
            verify(candidateRepository).findAll();
        }

        @Test
        @DisplayName("returns empty list when no candidates exist")
        void returnsEmptyListWhenNoCandidatesExist() {
            when(candidateRepository.findAll()).thenReturn(List.of());

            List<Candidate> result = candidateService.getAllCandidates();

            assertNotNull(result, "result must not be null");
            assertTrue(result.isEmpty(), "list should be empty");
        }
    }

    @Nested
    @DisplayName("getCandidateById")
    class GetCandidateById {

        @Test
        @DisplayName("returns candidate when found")
        void returnsCandidateWhenFound() {
            when(candidateRepository.findById(1L)).thenReturn(Optional.of(sampleCandidate));

            Candidate result = candidateService.getCandidateById(1L);

            assertNotNull(result, "result must not be null");
            assertAll("candidate fields",
                    () -> assertEquals(1L, result.getId(), "id should be 1"),
                    () -> assertEquals("Mark", result.getFirstName(), "firstName should match"),
                    () -> assertEquals("Rutte", result.getLastName(), "lastName should match"),
                    () -> assertTrue(result.isElected(), "should be elected")
            );
        }

        @Test
        @DisplayName("returns null when candidate does not exist")
        void returnsNullWhenCandidateNotFound() {
            when(candidateRepository.findById(999L)).thenReturn(Optional.empty());

            Candidate result = candidateService.getCandidateById(999L);

            assertNull(result, "should return null for unknown id");
        }

        @Test
        @DisplayName("calls repository with the correct id")
        void callsRepositoryWithCorrectId() {
            when(candidateRepository.findById(42L)).thenReturn(Optional.of(sampleCandidate));

            candidateService.getCandidateById(42L);

            verify(candidateRepository, times(1)).findById(42L);
        }
    }
}
