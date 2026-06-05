package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.ForumRequest;
import com.sem3_5.elections.dto.ForumResponse;
import com.sem3_5.elections.dto.LikeResponse;
import com.sem3_5.elections.dto.PagedResponse;
import com.sem3_5.elections.exceptions.ResourceNotFoundException;
import com.sem3_5.elections.security.JWToken;
import com.sem3_5.elections.service.ForumService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link ForumController}.
 *
 * The controller is created with a mocked {@link ForumService}, so no Spring
 * context is needed. We call the controller methods directly and check the
 * returned {@link ResponseEntity}. When the service returns null the controller
 * throws {@link ResourceNotFoundException}, which we test with assertThrows.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ForumController")
class ForumControllerTest {

    @Mock
    private ForumService forumService;

    @InjectMocks
    private ForumController forumController;

    private ForumResponse sampleForum;
    private JWToken sampleJwt;

    /** Sets up a sample forum response and a JWT token used in all tests. */
    @BeforeEach
    void setUp() {
        sampleForum = ForumResponse.builder()
                .id(1L)
                .title("Wat vind jij van de AOW-leeftijd?")
                .description("Discussie over de AOW-leeftijd in Nederland.")
                .type("Sociaal")
                .electionId("TK2023")
                .dateCreated(LocalDateTime.of(2024, 1, 15, 10, 0))
                .replyCount(5)
                .likeCount(12)
                .likedByMe(false)
                .build();

        sampleJwt = new JWToken("testuser", UUID.randomUUID(), "USER");
    }

    // getForums

    @Nested
    @DisplayName("getForums")
    class GetForums {

        /** Returns 200 with a paged body when forums exist. */
        @Test
        @DisplayName("returns 200 with paged response when forums exist")
        void returnsOkWithPagedResponse() {
            PagedResponse<ForumResponse> page = PagedResponse.of(List.of(sampleForum), 0, 10, 1L);
            when(forumService.getForumsPaged(any(), any(), any(), any(), any(), any(Pageable.class), any()))
                    .thenReturn(page);

            ResponseEntity<PagedResponse<ForumResponse>> response =
                    forumController.getForums(null, null, null, null, "newest", PageRequest.of(0, 10), null);

            PagedResponse<ForumResponse> body = response.getBody();
            assertNotNull(body, "body must not be null");
            assertAll("paged response",
                    () -> assertEquals(HttpStatus.OK, response.getStatusCode(), "status should be 200"),
                    () -> assertEquals(1, body.content().size(), "should contain one forum"),
                    () -> assertEquals(1L, body.totalElements(), "totalElements should be 1")
            );
        }

        /** Returns 200 with an empty list when there are no forums. */
        @Test
        @DisplayName("returns 200 with empty content when no forums exist")
        void returnsOkWithEmptyContentWhenNoForumsExist() {
            PagedResponse<ForumResponse> page = PagedResponse.of(List.of(), 0, 10, 0L);
            when(forumService.getForumsPaged(any(), any(), any(), any(), any(), any(Pageable.class), any()))
                    .thenReturn(page);

            ResponseEntity<PagedResponse<ForumResponse>> response =
                    forumController.getForums(null, null, null, null, "newest", PageRequest.of(0, 10), null);

            PagedResponse<ForumResponse> body = response.getBody();
            assertNotNull(body, "body must not be null");
            assertAll("empty page",
                    () -> assertEquals(HttpStatus.OK, response.getStatusCode(), "status should be 200"),
                    () -> assertTrue(body.content().isEmpty(), "content should be empty"),
                    () -> assertEquals(0L, body.totalElements(), "totalElements should be 0")
            );
        }

        /**
         * Each supported sort option should produce HTTP 200.
         *
         * @param sortOption the sort value passed as a query parameter
         */
        @ParameterizedTest(name = "sortBy={0} returns 200")
        @ValueSource(strings = {"newest", "oldest", "replies", "likes"})
        @DisplayName("returns 200 for all supported sort options")
        void returnsOkForAllSupportedSortOptions(String sortOption) {
            PagedResponse<ForumResponse> page = PagedResponse.of(List.of(sampleForum), 0, 10, 1L);
            when(forumService.getForumsPaged(any(), any(), any(), any(), eq(sortOption), any(Pageable.class), any()))
                    .thenReturn(page);

            ResponseEntity<PagedResponse<ForumResponse>> response =
                    forumController.getForums(null, null, null, null, sortOption, PageRequest.of(0, 10), null);

            assertEquals(HttpStatus.OK, response.getStatusCode(),
                    () -> "sort option \"" + sortOption + "\" should produce HTTP 200");
        }
    }

    // getForumById

    @Nested
    @DisplayName("getForumById")
    class GetForumById {

        /** Returns 200 with the forum data for a known ID. */
        @Test
        @DisplayName("returns 200 with full forum details for a known ID")
        void returnsOkForKnownId() {
            when(forumService.getForumById(eq("1"), any())).thenReturn(sampleForum);

            ResponseEntity<ForumResponse> response = forumController.getForumById("1", sampleJwt);

            ForumResponse body = response.getBody();
            assertNotNull(body, "body must not be null");
            assertAll("forum retrieval",
                    () -> assertEquals(HttpStatus.OK, response.getStatusCode(), "status should be 200"),
                    () -> assertEquals(1L, body.getId(), "id should be 1"),
                    () -> assertEquals("Sociaal", body.getType(), "type should be Sociaal"),
                    () -> assertEquals(12, body.getLikeCount(), "likeCount should be 12")
            );
        }

        /** Throws ResourceNotFoundException for an ID that does not exist. */
        @Test
        @DisplayName("throws ResourceNotFoundException when forum ID does not exist")
        void throwsResourceNotFoundForUnknownId() {
            when(forumService.getForumById(eq("999"), any()))
                    .thenThrow(new ResourceNotFoundException("Forum niet gevonden: 999"));

            assertThrows(ResourceNotFoundException.class,
                    () -> forumController.getForumById("999", null),
                    "service exception should propagate through the controller");
        }
    }

    // createForum

    @Nested
    @DisplayName("createForum")
    class CreateForum {

        /** Returns 201 with the created forum when the request is valid. */
        @Test
        @DisplayName("returns 201 with created forum for a valid request")
        void returns201WithCreatedForum() {
            ForumRequest request = buildRequest("Nieuw forum", "Beschrijving", "Politiek", "TK2023");
            when(forumService.createForum(any(), any())).thenReturn(sampleForum);

            ResponseEntity<ForumResponse> response = forumController.createForum(request, sampleJwt);

            ForumResponse body = response.getBody();
            assertNotNull(body, "body must not be null");
            assertAll("created forum",
                    () -> assertEquals(HttpStatus.CREATED, response.getStatusCode(), "status should be 201"),
                    () -> assertEquals(1L, body.getId(), "returned id should be 1")
            );
        }
    }

    // toggleLike

    @Nested
    @DisplayName("toggleLike")
    class ToggleLike {

        /** Returns 200 with liked=true and an incremented count after liking. */
        @Test
        @DisplayName("returns 200 with liked=true and incremented count after liking")
        void returnsOkWithLikedTrueAfterLiking() {
            when(forumService.toggleLike(eq("1"), any())).thenReturn(new LikeResponse(13, true));

            ResponseEntity<LikeResponse> response = forumController.toggleLike("1", sampleJwt);

            LikeResponse body = response.getBody();
            assertNotNull(body, "body must not be null");
            assertAll("like response",
                    () -> assertEquals(HttpStatus.OK, response.getStatusCode(), "status should be 200"),
                    () -> assertEquals(13, body.getLikeCount(), "like count should be 13"),
                    () -> assertTrue(body.isLiked(), "liked should be true")
            );
        }

        /** Returns 200 with liked=false after removing a like. */
        @Test
        @DisplayName("returns 200 with liked=false after unliking")
        void returnsOkWithLikedFalseAfterUnliking() {
            when(forumService.toggleLike(eq("1"), any())).thenReturn(new LikeResponse(11, false));

            ResponseEntity<LikeResponse> response = forumController.toggleLike("1", sampleJwt);

            LikeResponse body = response.getBody();
            assertNotNull(body, "body must not be null");
            assertFalse(body.isLiked(), () -> "liked should be false after removing the like");
        }

        /** Throws ResourceNotFoundException when the forum does not exist. */
        @Test
        @DisplayName("throws ResourceNotFoundException when forum does not exist")
        void throwsResourceNotFoundForUnknownForum() {
            when(forumService.toggleLike(eq("999"), any()))
                    .thenThrow(new ResourceNotFoundException("Forum niet gevonden: 999"));

            assertThrows(ResourceNotFoundException.class,
                    () -> forumController.toggleLike("999", sampleJwt),
                    "service exception should propagate through the controller");
        }
    }

    // updateForum

    @Nested
    @DisplayName("updateForum")
    class UpdateForum {

        /** Returns 200 with the updated forum when the request is valid. */
        @Test
        @DisplayName("returns 200 with updated forum for a valid request")
        void returnsOkWithUpdatedForum() {
            ForumRequest request = buildRequest("Aangepaste titel", "Aangepaste beschrijving.", "Politiek", "TK2023");
            ForumResponse updated = ForumResponse.builder()
                    .id(1L).title("Aangepaste titel").description("Aangepaste beschrijving.")
                    .type("Politiek").electionId("TK2023").dateCreated(LocalDateTime.now())
                    .build();
            when(forumService.updateForum(eq("1"), any(), any())).thenReturn(updated);

            ResponseEntity<ForumResponse> response = forumController.updateForum("1", request, sampleJwt);

            ForumResponse body = response.getBody();
            assertNotNull(body, "body must not be null");
            assertAll("updated forum",
                    () -> assertEquals(HttpStatus.OK, response.getStatusCode(), "status should be 200"),
                    () -> assertEquals("Aangepaste titel", body.getTitle(), "title should be updated")
            );
        }

        /** Throws ResourceNotFoundException when the forum ID does not exist. */
        @Test
        @DisplayName("throws ResourceNotFoundException when forum ID does not exist")
        void throwsResourceNotFoundForUnknownId() {
            ForumRequest request = buildRequest("Titel", "Beschrijving", "Politiek", "TK2023");
            when(forumService.updateForum(eq("999"), any(), any()))
                    .thenThrow(new ResourceNotFoundException("Forum niet gevonden: 999"));

            assertThrows(ResourceNotFoundException.class,
                    () -> forumController.updateForum("999", request, sampleJwt),
                    "service exception should propagate through the controller");
        }
    }

    // deleteForum

    @Nested
    @DisplayName("deleteForum")
    class DeleteForum {

        /** Returns 200 with the deleted forum body on success. */
        @Test
        @DisplayName("returns 200 with deleted forum body on success")
        void returnsOkWithDeletedForumOnSuccess() {
            when(forumService.deleteForum(eq("1"), any())).thenReturn(sampleForum);

            ResponseEntity<ForumResponse> response = forumController.deleteForum("1", sampleJwt);

            ForumResponse body = response.getBody();
            assertNotNull(body, "body must not be null");
            assertAll("delete response",
                    () -> assertEquals(HttpStatus.OK, response.getStatusCode(), "status should be 200"),
                    () -> assertEquals(1L, body.getId(), "deleted forum id should be 1")
            );
        }

        /** Throws ResourceNotFoundException when the forum ID does not exist. */
        @Test
        @DisplayName("throws ResourceNotFoundException when forum ID does not exist")
        void throwsResourceNotFoundForUnknownId() {
            when(forumService.deleteForum(eq("999"), any()))
                    .thenThrow(new ResourceNotFoundException("Forum niet gevonden: 999"));

            assertThrows(ResourceNotFoundException.class,
                    () -> forumController.deleteForum("999", sampleJwt),
                    "service exception should propagate through the controller");
        }
    }

    // helpers

    private ForumRequest buildRequest(String title, String description, String type, String electionId) {
        ForumRequest r = new ForumRequest();
        r.setTitle(title);
        r.setDescription(description);
        r.setType(type);
        r.setElectionId(electionId);
        return r;
    }
}
