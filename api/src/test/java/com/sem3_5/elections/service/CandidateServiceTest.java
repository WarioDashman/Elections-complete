package com.sem3_5.elections.service;

import com.sem3_5.elections.model.Candidate;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.repository.CandidateRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for CandidateService
 *
 * Tests cover:
 * - Happy path scenarios (successful retrieval)
 * - Unhappy path scenarios (null, not found)
 * - Edge cases (empty lists, null values)
 * - Mocking of repository layer
 * - Transactional behavior verification
 *
 * Using Mockito framework for dependency injection and mocking.
 */
@DisplayName("Candidate Service Tests")
@ExtendWith(MockitoExtension.class)
class CandidateServiceTest {

    @Mock
    private CandidateRepository candidateRepository;

    @InjectMocks
    private CandidateServiceImpl candidateService;

    private Candidate testCandidate;
    private Party testParty;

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
    }

    @Nested
    @DisplayName("getAllCandidates()")
    class GetAllCandidatesTests {

        @Test
        @DisplayName("Should return all candidates successfully (Happy path)")
        void getAllCandidates_Success() {
            // Arrange
            Candidate candidate2 = new Candidate();
            candidate2.setId(2L);
            candidate2.setFirstName("Maria");
            candidate2.setLastName("Jansen");
            candidate2.setParty(testParty);

            Candidate candidate3 = new Candidate();
            candidate3.setId(3L);
            candidate3.setFirstName("Peter");
            candidate3.setLastName("Smit");
            candidate3.setParty(testParty);

            List<Candidate> expectedCandidates = Arrays.asList(testCandidate, candidate2, candidate3);
            when(candidateRepository.findAll()).thenReturn(expectedCandidates);

            // Act
            List<Candidate> result = candidateService.getAllCandidates();

            // Assert
            assertNotNull(result, "Result should not be null");
            assertEquals(3, result.size(), "Should return 3 candidates");
            assertEquals("Jan", result.get(0).getFirstName(), "First candidate should be Jan");
            assertEquals("Maria", result.get(1).getFirstName(), "Second candidate should be Maria");
            assertEquals("Peter", result.get(2).getFirstName(), "Third candidate should be Peter");

            // Verify repository was called exactly once
            verify(candidateRepository, times(1)).findAll();
            verify(candidateRepository, only()).findAll();
        }

        @Test
        @DisplayName("Should return empty list when no candidates exist (Happy path - edge case)")
        void getAllCandidates_EmptyList() {
            // Arrange
            when(candidateRepository.findAll()).thenReturn(Collections.emptyList());

            // Act
            List<Candidate> result = candidateService.getAllCandidates();

            // Assert
            assertNotNull(result, "Result should not be null");
            assertTrue(result.isEmpty(), "Result should be empty");
            assertEquals(0, result.size(), "Size should be 0");

            verify(candidateRepository, times(1)).findAll();
        }

        @Test
        @DisplayName("Should handle large dataset efficiently (Performance test)")
        void getAllCandidates_LargeDataset() {
            // Arrange - Create 1000 candidates
            List<Candidate> largeCandidateList = new ArrayList<>();
            for (int i = 0; i < 1000; i++) {
                Candidate c = new Candidate();
                c.setId((long) i);
                c.setFirstName("Candidate" + i);
                c.setLastName("Test");
                largeCandidateList.add(c);
            }
            when(candidateRepository.findAll()).thenReturn(largeCandidateList);

            // Act
            long startTime = System.currentTimeMillis();
            List<Candidate> result = candidateService.getAllCandidates();
            long endTime = System.currentTimeMillis();

            // Assert
            assertEquals(1000, result.size(), "Should contain 1000 candidates");
            assertTrue(endTime - startTime < 1000, "Should complete within 1 second");

            verify(candidateRepository, times(1)).findAll();
        }

        @Test
        @DisplayName("Should return list with null candidates handled (Edge case)")
        void getAllCandidates_WithNullElements() {
            // Arrange
            List<Candidate> candidatesWithNull = Arrays.asList(testCandidate, null, new Candidate());
            when(candidateRepository.findAll()).thenReturn(candidatesWithNull);

            // Act
            List<Candidate> result = candidateService.getAllCandidates();

            // Assert
            assertEquals(3, result.size(), "Should return 3 elements including null");
            assertNotNull(result.get(0), "First element should not be null");
            assertNull(result.get(1), "Second element should be null");

            verify(candidateRepository, times(1)).findAll();
        }

        @Test
        @DisplayName("Should handle repository exception (Unhappy path)")
        void getAllCandidates_RepositoryException() {
            // Arrange
            when(candidateRepository.findAll()).thenThrow(new RuntimeException("Database connection failed"));

            // Act & Assert
            assertThrows(RuntimeException.class, () -> candidateService.getAllCandidates(),
                    "Should propagate repository exception");

            verify(candidateRepository, times(1)).findAll();
        }

        @Test
        @DisplayName("Should maintain order from repository (Data integrity test)")
        void getAllCandidates_MaintainsOrder() {
            // Arrange
            List<Candidate> orderedCandidates = new ArrayList<>();
            for (int i = 5; i >= 1; i--) {
                Candidate c = new Candidate();
                c.setId((long) i);
                c.setListPosition((long) i);
                orderedCandidates.add(c);
            }
            when(candidateRepository.findAll()).thenReturn(orderedCandidates);

            // Act
            List<Candidate> result = candidateService.getAllCandidates();

            // Assert - Verify order is maintained (not sorted)
            assertEquals(5L, result.get(0).getId(), "First ID should be 5");
            assertEquals(1L, result.get(4).getId(), "Last ID should be 1");

            verify(candidateRepository, times(1)).findAll();
        }
    }

    @Nested
    @DisplayName("getCandidateById(Long candidateId)")
    class GetCandidateByIdTests {

        @Test
        @DisplayName("Should return candidate when found (Happy path)")
        void getCandidateById_Found() {
            // Arrange
            when(candidateRepository.findById(1L)).thenReturn(Optional.of(testCandidate));

            // Act
            Candidate result = candidateService.getCandidateById(1L);

            // Assert
            assertNotNull(result, "Result should not be null");
            assertEquals(1L, result.getId(), "Should return correct candidate ID");
            assertEquals("Jan", result.getFirstName(), "Should return correct first name");
            assertEquals("VVD", result.getParty().getName(), "Should have correct party");
            assertTrue(result.isElected(), "Candidate should be marked as elected");
            assertEquals(45231L, result.getNationalVotes(), "Should have correct vote count");

            verify(candidateRepository, times(1)).findById(1L);
        }

        @Test
        @DisplayName("Should return null when candidate not found (Unhappy path)")
        void getCandidateById_NotFound() {
            // Arrange
            when(candidateRepository.findById(999L)).thenReturn(Optional.empty());

            // Act
            Candidate result = candidateService.getCandidateById(999L);

            // Assert
            assertNull(result, "Should return null when not found");

            verify(candidateRepository, times(1)).findById(999L);
        }

        @Test
        @DisplayName("Should return null for null ID (Edge case)")
        void getCandidateById_NullId() {
            // Arrange
            when(candidateRepository.findById((Long) null)).thenReturn(Optional.empty());

            // Act
            Candidate result = candidateService.getCandidateById(null);

            // Assert
            assertNull(result, "Should return null for null ID");

            verify(candidateRepository, times(1)).findById((Long) null);
        }

        @Test
        @DisplayName("Should handle zero ID (Edge case)")
        void getCandidateById_ZeroId() {
            // Arrange
            when(candidateRepository.findById(0L)).thenReturn(Optional.empty());

            // Act
            Candidate result = candidateService.getCandidateById(0L);

            // Assert
            assertNull(result, "Should return null for ID 0");

            verify(candidateRepository, times(1)).findById(0L);
        }

        @Test
        @DisplayName("Should handle negative ID (Edge case)")
        void getCandidateById_NegativeId() {
            // Arrange
            when(candidateRepository.findById(-1L)).thenReturn(Optional.empty());

            // Act
            Candidate result = candidateService.getCandidateById(-1L);

            // Assert
            assertNull(result, "Should return null for negative ID");

            verify(candidateRepository, times(1)).findById(-1L);
        }

        @Test
        @DisplayName("Should return candidate with all fields populated (Data integrity test)")
        void getCandidateById_AllFieldsPopulated() {
            // Arrange
            when(candidateRepository.findById(1L)).thenReturn(Optional.of(testCandidate));

            // Act
            Candidate result = candidateService.getCandidateById(1L);

            // Assert - Verify all fields
            assertEquals(1L, result.getId());
            assertEquals("TK2023-Partial", result.getElection().getId());
            assertNotNull(result.getParty());
            assertEquals(1L, result.getListPosition());
            assertEquals("J.P.", result.getInitials());
            assertEquals("Jan", result.getFirstName());
            assertEquals("Pieterse", result.getLastName());
            assertEquals("male", result.getGender());
            assertEquals("Amsterdam", result.getLocality());
            assertTrue(result.isElected());
            assertEquals(2L, result.getRanking());
            assertEquals("JP001", result.getShortCode());
            assertEquals(45231L, result.getNationalVotes());

            verify(candidateRepository, times(1)).findById(1L);
        }

        @Test
        @DisplayName("Should return candidate without party (Edge case)")
        void getCandidateById_NoParty() {
            // Arrange
            Candidate candidateNoParty = new Candidate();
            candidateNoParty.setId(10L);
            candidateNoParty.setFirstName("Orphan");
            candidateNoParty.setLastName("Candidate");
            candidateNoParty.setParty(null);

            when(candidateRepository.findById(10L)).thenReturn(Optional.of(candidateNoParty));

            // Act
            Candidate result = candidateService.getCandidateById(10L);

            // Assert
            assertNotNull(result, "Should return candidate");
            assertNull(result.getParty(), "Party should be null");
            assertEquals("Orphan", result.getFirstName());

            verify(candidateRepository, times(1)).findById(10L);
        }

        @Test
        @DisplayName("Should handle repository exception (Unhappy path)")
        void getCandidateById_RepositoryException() {
            // Arrange
            when(candidateRepository.findById(1L))
                    .thenThrow(new RuntimeException("Database connection failed"));

            // Act & Assert
            assertThrows(RuntimeException.class, () -> candidateService.getCandidateById(1L),
                    "Should propagate repository exception");

            verify(candidateRepository, times(1)).findById(1L);
        }

        @Test
        @DisplayName("Should verify correct repository method called with correct parameter")
        void getCandidateById_VerifyRepositoryCalled() {
            // Arrange
            when(candidateRepository.findById(1L)).thenReturn(Optional.of(testCandidate));

            // Act
            candidateService.getCandidateById(1L);

            // Assert - Using ArgumentCaptor to verify exact parameter
            ArgumentCaptor<Long> idCaptor = ArgumentCaptor.forClass(Long.class);
            verify(candidateRepository).findById(idCaptor.capture());
            assertEquals(1L, idCaptor.getValue(), "Repository should be called with correct ID");

            verify(candidateRepository, times(1)).findById(any(Long.class));
        }

        @Test
        @DisplayName("Should handle concurrent requests (Concurrency test)")
        void getCandidateById_ConcurrentRequests() throws InterruptedException {
            // Arrange
            when(candidateRepository.findById(1L)).thenReturn(Optional.of(testCandidate));

            // Act - Simulate concurrent requests
            Thread thread1 = new Thread(() -> {
                Candidate result = candidateService.getCandidateById(1L);
                assertNotNull(result);
            });

            Thread thread2 = new Thread(() -> {
                Candidate result = candidateService.getCandidateById(1L);
                assertNotNull(result);
            });

            thread1.start();
            thread2.start();
            thread1.join();
            thread2.join();

            // Assert
            verify(candidateRepository, times(2)).findById(1L);
        }
    }

    @Nested
    @DisplayName("Service Lifecycle Tests")
    class ServiceLifecycleTests {

        @Test
        @DisplayName("Should initialize service correctly (Dependency injection test)")
        void serviceInitialization() {
            // Assert - Service should be initialized with mocked repository
            assertNotNull(candidateService, "Service should be initialized");
            assertNotNull(candidateRepository, "Repository should be injected");
        }

        @Test
        @DisplayName("Should handle multiple sequential calls (State test)")
        void multipleSequentialCalls() {
            // Arrange
            when(candidateRepository.findAll()).thenReturn(Arrays.asList(testCandidate));
            when(candidateRepository.findById(1L)).thenReturn(Optional.of(testCandidate));

            // Act
            List<Candidate> all = candidateService.getAllCandidates();
            Candidate byId = candidateService.getCandidateById(1L);
            List<Candidate> all2 = candidateService.getAllCandidates();

            // Assert
            assertNotNull(all);
            assertNotNull(byId);
            assertNotNull(all2);
            assertEquals(1, all.size());
            assertEquals(1, all2.size());

            verify(candidateRepository, times(2)).findAll();
            verify(candidateRepository, times(1)).findById(1L);
        }
    }

    @Nested
    @DisplayName("Transactional Behavior Tests")
    class TransactionalBehaviorTests {

        @Test
        @DisplayName("Should apply transactional semantics (Note: Full verification requires Spring context)")
        void transactionalSemantics() {
            // Note: @Transactional is class-level annotation on CandidateService
            // Full transaction behavior requires Spring integration tests
            // This test verifies the basic behavior is not broken

            // Arrange
            when(candidateRepository.findAll()).thenReturn(Collections.singletonList(testCandidate));

            // Act
            List<Candidate> result = candidateService.getAllCandidates();

            // Assert
            assertNotNull(result, "Transaction should complete successfully");
            assertFalse(result.isEmpty(), "Should retrieve data within transaction");

            verify(candidateRepository, times(1)).findAll();
        }
    }
}

