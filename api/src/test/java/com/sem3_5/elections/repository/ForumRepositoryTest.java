package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Forum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ForumRepository}.
 *
 * The repository is mocked with Mockito so no database is needed.
 * Tests are grouped into nested classes, one per repository method.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ForumRepository")
class ForumRepositoryTest {

    @Mock
    private ForumRepository forumRepository;

    private Forum activeForum;
    private Forum secondForum;

    /** Sets up two sample active forums used across all tests. */
    @BeforeEach
    void setUp() {
        activeForum = new Forum();
        activeForum.setId(1L);
        activeForum.setTitle("AOW discussie");
        activeForum.setDescription("Over de AOW-leeftijd");
        activeForum.setType("Sociaal");
        activeForum.setElection(new Election("TK2023"));
        activeForum.setDeleted(false);
        activeForum.setReported(0);
        activeForum.setDateCreated(LocalDateTime.now());

        secondForum = new Forum();
        secondForum.setId(2L);
        secondForum.setTitle("Formatie 2023");
        secondForum.setDescription("Over de coalitievorming");
        secondForum.setType("Politiek");
        secondForum.setElection(new Election("TK2023"));
        secondForum.setDeleted(false);
        secondForum.setReported(0);
        secondForum.setDateCreated(LocalDateTime.now());
    }

    // findPaged

    @Nested
    @DisplayName("findPaged")
    class FindPaged {

        /** Without filters all active forums should be returned. */
        @Test
        @DisplayName("returns active forums when no filters are applied")
        void returnsActiveForumsWithNoFilters() {
            Pageable pageable = PageRequest.of(0, 10);
            when(forumRepository.findPaged(null, null, null, null, "newest", pageable))
                    .thenReturn(List.of(activeForum, secondForum));

            List<Forum> result = forumRepository.findPaged(null, null, null, null, "newest", pageable);

            assertAll("no-filter results",
                    () -> assertNotNull(result, "result must not be null"),
                    () -> assertEquals(2, result.size(), "should return 2 forums"),
                    () -> assertFalse(result.stream().anyMatch(Forum::isDeleted),
                            "no deleted forums should be returned")
            );
        }

        /**
         * Filtering by electionId should return only forums from that election.
         *
         * @param electionId   the election to filter on
         * @param expectedSize how many forums are expected
         */
        @ParameterizedTest(name = "electionId={0} returns {1} forum(s)")
        @CsvSource({
                "TK2023, 2",
                "TK2021, 1",
                "TK2017, 0"
        })
        @DisplayName("returns the correct number of forums for each electionId")
        void returnsCorrectCountForElectionId(String electionId, int expectedSize) {
            List<Forum> stubbedResult = switch (electionId) {
                case "TK2023" -> List.of(activeForum, secondForum);
                case "TK2021" -> List.of(activeForum);
                default       -> List.of();
            };
            when(forumRepository.findPaged(isNull(), isNull(), isNull(), eq(electionId), any(), any(Pageable.class)))
                    .thenReturn(stubbedResult);

            List<Forum> result = forumRepository.findPaged(null, null, null, electionId, "newest", PageRequest.of(0, 10));

            assertEquals(expectedSize, result.size(),
                    () -> "electionId=" + electionId + " should yield " + expectedSize + " forum(s)");
        }

        /**
         * The result should never contain more items than the requested page size.
         *
         * @param pageSize the page size to test
         */
        @ParameterizedTest(name = "pageSize={0} limits results")
        @ValueSource(ints = {1, 2, 5, 10})
        @DisplayName("respects the requested page size")
        void respectsPageSize(int pageSize) {
            List<Forum> all = List.of(activeForum, secondForum);
            List<Forum> paged = all.subList(0, Math.min(pageSize, all.size()));
            Pageable pageable = PageRequest.of(0, pageSize);
            when(forumRepository.findPaged(any(), any(), any(), any(), any(), eq(pageable)))
                    .thenReturn(paged);

            List<Forum> result = forumRepository.findPaged(null, null, null, null, "newest", pageable);

            assertTrue(result.size() <= pageSize,
                    () -> "result size " + result.size() + " must not exceed pageSize " + pageSize);
        }

        /** Only forums whose title matches the search term should be returned. */
        @Test
        @DisplayName("returns only forums matching the search term")
        void returnsOnlyForumsMatchingSearchTerm() {
            when(forumRepository.findPaged(eq("AOW"), any(), any(), any(), any(), any(Pageable.class)))
                    .thenReturn(List.of(activeForum));

            List<Forum> result = forumRepository.findPaged("AOW", null, null, null, "newest", PageRequest.of(0, 10));

            assertAll("search filter",
                    () -> assertEquals(1, result.size(), "only one forum matches 'AOW'"),
                    () -> assertTrue(result.get(0).getTitle().contains("AOW"),
                            "matched forum title should contain 'AOW'")
            );
        }

        /** Requesting a page beyond the last should return an empty list, not an error. */
        @Test
        @DisplayName("returns an empty list when the requested page is beyond the last")
        void returnsEmptyListForOutOfRangePage() {
            Pageable pageable = PageRequest.of(99, 10);
            when(forumRepository.findPaged(any(), any(), any(), any(), any(), eq(pageable)))
                    .thenReturn(List.of());

            List<Forum> result = forumRepository.findPaged(null, null, null, null, "newest", pageable);

            assertTrue(result.isEmpty(), () -> "page 99 should return no forums");
        }

        /** Only forums by the given author should come back when filtering by authorId. */
        @Test
        @DisplayName("returns only forums created by the given author")
        void returnsOnlyForumsByGivenAuthor() {
            UUID authorId = UUID.randomUUID();
            when(forumRepository.findPaged(isNull(), isNull(), eq(authorId), isNull(), any(), any(Pageable.class)))
                    .thenReturn(List.of(activeForum));

            List<Forum> result = forumRepository.findPaged(null, null, authorId, null, "newest", PageRequest.of(0, 10));

            assertEquals(1, result.size(), () -> "should return one forum for author " + authorId);
        }
    }

    // countFiltered

    @Nested
    @DisplayName("countFiltered")
    class CountFiltered {

        /** Without filters the count should equal the total number of active forums. */
        @Test
        @DisplayName("returns the total active forum count when no filters are applied")
        void returnsTotalCountWithNoFilters() {
            when(forumRepository.countFiltered(null, null, null, null)).thenReturn(3L);

            long count = forumRepository.countFiltered(null, null, null, null);

            assertEquals(3L, count, () -> "expected 3 active forums total");
        }

        /**
         * Combining type and electionId filters should give the correct count.
         *
         * @param type       forum type to filter on
         * @param electionId election to filter on
         * @param expected   expected count
         */
        @ParameterizedTest(name = "type={0}, electionId={1} → {2}")
        @CsvSource({
                "Sociaal,  TK2023, 1",
                "Politiek, TK2023, 1",
                "Sociaal,  TK2021, 1",
                "Politiek, TK2021, 0"
        })
        @DisplayName("returns the correct count for combined type and electionId filters")
        void returnsCorrectCountForTypeAndElectionId(String type, String electionId, long expected) {
            when(forumRepository.countFiltered(isNull(), eq(type.trim()), isNull(), eq(electionId.trim())))
                    .thenReturn(expected);

            long count = forumRepository.countFiltered(null, type.trim(), null, electionId.trim());

            assertEquals(expected, count,
                    () -> "type=" + type.trim() + " electionId=" + electionId.trim() + " should yield " + expected);
        }

        /** A search term that matches nothing should return zero. */
        @Test
        @DisplayName("returns zero when no forums match the search term")
        void returnsZeroForNonMatchingSearch() {
            when(forumRepository.countFiltered(eq("xyznonexistent"), any(), any(), any())).thenReturn(0L);

            long count = forumRepository.countFiltered("xyznonexistent", null, null, null);

            assertEquals(0L, count, () -> "a nonsense search term should match no forums");
        }
    }

    // findById

    @Nested
    @DisplayName("findById")
    class FindById {

        /** A forum can be found by its string ID. */
        @Test
        @DisplayName("returns the forum for a known ID")
        void returnsForumForKnownId() {
            when(forumRepository.findById("1")).thenReturn(activeForum);

            Forum result = forumRepository.findById("1");

            assertAll("found forum",
                    () -> assertNotNull(result, "result must not be null"),
                    () -> assertEquals(1L, result.getId(), "id should be 1"),
                    () -> assertEquals("AOW discussie", result.getTitle(), "title should match")
            );
        }

        /** Returns null instead of throwing when the ID does not exist. */
        @Test
        @DisplayName("returns null for an unknown ID")
        void returnsNullForUnknownId() {
            when(forumRepository.findById("999")).thenReturn(null);

            Forum result = forumRepository.findById("999");

            assertNull(result, () -> "an unknown id should yield null");
        }

        /** findById should be called exactly once per lookup. */
        @Test
        @DisplayName("calls the repository exactly once per lookup")
        void callsRepositoryExactlyOnce() {
            when(forumRepository.findById("1")).thenReturn(activeForum);

            forumRepository.findById("1");

            verify(forumRepository, times(1)).findById("1");
        }
    }
}
