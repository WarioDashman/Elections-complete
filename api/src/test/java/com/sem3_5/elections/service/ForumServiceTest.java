package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.ForumRequest;
import com.sem3_5.elections.dto.ForumResponse;
import com.sem3_5.elections.dto.LikeResponse;
import com.sem3_5.elections.dto.PagedResponse;
import com.sem3_5.elections.mapper.ForumMapper;
import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Forum;
import com.sem3_5.elections.repository.AccountRepository;
import com.sem3_5.elections.repository.ElectionRepository;
import com.sem3_5.elections.repository.ForumRepository;
import com.sem3_5.elections.repository.PartyRepository;
import com.sem3_5.elections.security.JWToken;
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

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ForumServiceImpl}.
 *
 * All dependencies are mocked so no database or Spring context is needed.
 * Tests are grouped into nested classes, one per service method.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ForumService")
class ForumServiceTest {

    @Mock
    private ForumRepository forumRepository;

    @Mock
    private ForumMapper forumMapper;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private EmailService emailService;

    @Mock
    private PartyFollowService partyFollowService;

    @Mock
    private NotificationService notificationService;

    @Mock
    private PartyRepository partyRepository;

    @Mock
    private ElectionRepository electionRepository;

    @Mock
    private UserFollowService userFollowService;

    @InjectMocks
    private ForumServiceImpl forumService;

    private UUID accountId;
    private Account author;
    private Forum forum;
    private ForumResponse forumResponse;
    private JWToken jwt;

    /** Sets up a sample account, forum entity, response DTO and JWT token. */
    @BeforeEach
    void setUp() {
        accountId = UUID.randomUUID();

        author = new Account();
        author.setId(accountId);
        author.setName("Test Gebruiker");
        author.setEmail("test@example.com");

        forum = new Forum();
        forum.setId(1L);
        forum.setTitle("Wat vind jij van de AOW-leeftijd?");
        forum.setDescription("Discussie over de AOW-leeftijd.");
        forum.setType("Sociaal");
        forum.setElection(new Election("TK2023"));
        forum.setAuthor(author);
        forum.setDateCreated(LocalDateTime.now());
        forum.setLikedBy(new HashSet<>());
        forum.setDeleted(false);
        forum.setReported(0);

        forumResponse = ForumResponse.builder()
                .id(1L)
                .title("Wat vind jij van de AOW-leeftijd?")
                .description("Discussie over de AOW-leeftijd.")
                .type("Sociaal")
                .electionId("TK2023")
                .dateCreated(forum.getDateCreated())
                .replyCount(0)
                .likeCount(0)
                .likedByMe(false)
                .build();

        jwt = new JWToken("testuser", accountId, "USER");
    }

    // getAllForums

    @Nested
    @DisplayName("getAllForums")
    class GetAllForums {

        /** Deleted and over-reported forums should not appear in the result. */
        @Test
        @DisplayName("returns only active forums, excluding deleted and over-reported ones")
        void returnsOnlyActiveForums() {
            Forum deletedForum = new Forum();
            deletedForum.setDeleted(true);
            deletedForum.setLikedBy(new HashSet<>());

            Forum reportedForum = new Forum();
            reportedForum.setDeleted(false);
            reportedForum.setReported(5);
            reportedForum.setLikedBy(new HashSet<>());

            when(forumRepository.findAll()).thenReturn(List.of(forum, deletedForum, reportedForum));
            when(forumMapper.toResponse(forum)).thenReturn(forumResponse);

            List<ForumResponse> result = forumService.getAllForums(null);

            assertAll("active-only filter",
                    () -> assertNotNull(result, "result must not be null"),
                    () -> assertEquals(1, result.size(), "only the active forum should be returned"),
                    () -> assertEquals(1L, result.get(0).getId(), "returned forum should have id 1")
            );
        }

        /** When the user has liked a forum, likedByMe should be true. */
        @Test
        @DisplayName("sets likedByMe=true for forums liked by the authenticated user")
        void setsLikedByMeWhenForumIsLikedByCurrentUser() {
            forum.getLikedBy().add(author);

            ForumResponse responseWithLike = ForumResponse.builder()
                    .id(1L).title("Test").description("Desc").type("Sociaal")
                    .electionId("TK2023").dateCreated(LocalDateTime.now())
                    .likeCount(1).likedByMe(false).build();

            when(forumRepository.findAll()).thenReturn(List.of(forum));
            when(forumMapper.toResponse(forum)).thenReturn(responseWithLike);

            List<ForumResponse> result = forumService.getAllForums(jwt);

            assertTrue(result.get(0).isLikedByMe(),
                    () -> "likedByMe should be true when the user has liked this forum");
        }
    }

    // getForumById

    @Nested
    @DisplayName("getForumById")
    class GetForumById {

        /** A known active forum should be returned and the view count saved. */
        @Test
        @DisplayName("returns forum and increments view count for a known, active ID")
        void returnsForumAndIncrementsViewCount() {
            when(forumRepository.findById("1")).thenReturn(forum);
            when(forumMapper.toResponse(forum)).thenReturn(forumResponse);
            when(forumRepository.save(forum)).thenReturn(forum);

            ForumResponse result = forumService.getForumById("1", null);

            assertAll("forum retrieval",
                    () -> assertNotNull(result, "result must not be null"),
                    () -> assertEquals(1L, result.getId(), "returned forum should have id 1")
            );
            verify(forumRepository).save(forum);
        }

        /** A deleted forum should throw ResourceNotFoundException. */
        @Test
        @DisplayName("throws ResourceNotFoundException for a deleted forum")
        void throwsForDeletedForum() {
            forum.setDeleted(true);
            when(forumRepository.findById("1")).thenReturn(forum);

            assertThrows(com.sem3_5.elections.exceptions.ResourceNotFoundException.class,
                    () -> forumService.getForumById("1", null),
                    "a deleted forum should throw ResourceNotFoundException");
        }

        /** Throws ResourceNotFoundException when the forum ID does not exist. */
        @Test
        @DisplayName("throws ResourceNotFoundException when forum ID does not exist")
        void throwsForUnknownId() {
            when(forumRepository.findById("999")).thenReturn(null);

            assertThrows(com.sem3_5.elections.exceptions.ResourceNotFoundException.class,
                    () -> forumService.getForumById("999", null),
                    "an unknown id should throw ResourceNotFoundException");
        }
    }

    // getForumsPaged

    @Nested
    @DisplayName("getForumsPaged")
    class GetForumsPaged {

        /** Should return a correctly assembled PagedResponse with one forum. */
        @Test
        @DisplayName("returns correct paged response metadata when results exist")
        void returnsPagedResponse() {
            Pageable pageable = PageRequest.of(0, 10);

            when(forumRepository.findPaged(isNull(), isNull(), isNull(), eq("TK2023"), eq("newest"), eq(pageable)))
                    .thenReturn(List.of(forum));
            when(forumRepository.countFiltered(isNull(), isNull(), isNull(), eq("TK2023")))
                    .thenReturn(1L);
            when(forumMapper.toResponse(forum)).thenReturn(forumResponse);

            PagedResponse<ForumResponse> result = forumService.getForumsPaged(
                    null, null, null, "TK2023", "newest", pageable, null);

            assertAll("paged response",
                    () -> assertEquals(1, result.content().size(), "should contain one forum"),
                    () -> assertEquals(1L, result.totalElements(), "totalElements should be 1"),
                    () -> assertEquals(1, result.totalPages(), "totalPages should be 1"),
                    () -> assertEquals(0, result.page(), "page index should be 0")
            );
        }

        /** The search term should be passed to the repository unchanged. */
        @Test
        @DisplayName("forwards the search term to the repository")
        void forwardsSearchTermToRepository() {
            Pageable pageable = PageRequest.of(0, 10);

            when(forumRepository.findPaged(eq("AOW"), isNull(), isNull(), isNull(), eq("newest"), eq(pageable)))
                    .thenReturn(List.of(forum));
            when(forumRepository.countFiltered(eq("AOW"), isNull(), isNull(), isNull()))
                    .thenReturn(1L);
            when(forumMapper.toResponse(forum)).thenReturn(forumResponse);

            forumService.getForumsPaged("AOW", null, null, null, "newest", pageable, null);

            verify(forumRepository).findPaged(eq("AOW"), isNull(), isNull(), isNull(), eq("newest"), eq(pageable));
        }

        /** Zero total elements should result in zero total pages. */
        @Test
        @DisplayName("returns zero totalPages when no forums match the query")
        void returnsZeroTotalPagesWhenEmpty() {
            Pageable pageable = PageRequest.of(0, 10);

            when(forumRepository.findPaged(any(), any(), any(), any(), any(), any(Pageable.class)))
                    .thenReturn(List.of());
            when(forumRepository.countFiltered(any(), any(), any(), any()))
                    .thenReturn(0L);

            PagedResponse<ForumResponse> result = forumService.getForumsPaged(
                    null, null, null, null, "newest", pageable, null);

            assertAll("empty page",
                    () -> assertTrue(result.content().isEmpty(), "content should be empty"),
                    () -> assertEquals(0L, result.totalElements(), "totalElements should be 0"),
                    () -> assertEquals(0, result.totalPages(), "totalPages should be 0")
            );
        }

        /**
         * The requested page size should be forwarded to the repository as-is.
         *
         * @param pageSize the page size to test
         */
        @ParameterizedTest(name = "pageSize={0} is forwarded to the repository")
        @ValueSource(ints = {1, 5, 10, 25, 50})
        @DisplayName("forwards the requested page size to the repository")
        void forwardsPageSizeToRepository(int pageSize) {
            Pageable pageable = PageRequest.of(0, pageSize);

            when(forumRepository.findPaged(any(), any(), any(), any(), any(), eq(pageable)))
                    .thenReturn(List.of());
            when(forumRepository.countFiltered(any(), any(), any(), any()))
                    .thenReturn(0L);

            forumService.getForumsPaged(null, null, null, null, "newest", pageable, null);

            verify(forumRepository).findPaged(any(), any(), any(), any(), any(), eq(pageable));
        }
    }

    // createForum

    @Nested
    @DisplayName("createForum")
    class CreateForum {

        /** A valid request from a known account should return the saved forum. */
        @Test
        @DisplayName("returns created forum when the account exists")
        void returnsCreatedForumWhenAccountExists() {
            ForumRequest request = buildRequest("Nieuw forum", "Beschrijving", "Politiek", "TK2023");

            when(accountRepository.findById(accountId.toString())).thenReturn(author);
            when(forumMapper.toEntity(request)).thenReturn(forum);
            when(forumRepository.save(forum)).thenReturn(forum);
            when(forumMapper.toResponse(forum)).thenReturn(forumResponse);
            when(userFollowService.getFollowerIds(any())).thenReturn(List.of());

            ForumResponse result = forumService.createForum(request, jwt);

            assertAll("created forum",
                    () -> assertNotNull(result, "result must not be null"),
                    () -> assertEquals(1L, result.getId(), "returned forum should have id 1")
            );
            verify(forumRepository).save(forum);
        }

        /** When the account is not found, UnAuthorizedException should be thrown and nothing saved. */
        @Test
        @DisplayName("throws UnAuthorizedException and does not save when the account is unknown")
        void throwsUnauthorizedAndDoesNotSaveWhenAccountNotFound() {
            ForumRequest request = buildRequest("Test", "Test", "Politiek", "TK2023");

            when(accountRepository.findById(accountId.toString())).thenReturn(null);

            assertThrows(com.sem3_5.elections.exceptions.UnAuthorizedException.class,
                    () -> forumService.createForum(request, jwt),
                    "an unknown account should throw UnAuthorizedException");
            verify(forumRepository, never()).save(any());
        }
    }

    // toggleLike

    @Nested
    @DisplayName("toggleLike")
    class ToggleLike {

        /** Liking a forum that was not yet liked should return liked=true and count 1. */
        @Test
        @DisplayName("adds a like when the forum was not yet liked by the user")
        void addsLikeWhenForumWasNotYetLiked() {
            when(forumRepository.findById("1")).thenReturn(forum);
            when(accountRepository.findById(accountId.toString())).thenReturn(author);
            when(forumRepository.save(forum)).thenReturn(forum);

            LikeResponse result = forumService.toggleLike("1", jwt);

            assertAll("add like",
                    () -> assertNotNull(result, "result must not be null"),
                    () -> assertTrue(result.isLiked(), "liked should be true after toggling"),
                    () -> assertEquals(1, result.getLikeCount(), "like count should be 1")
            );
        }

        /** Liking a forum the user already liked should remove the like and return liked=false. */
        @Test
        @DisplayName("removes the like when the forum was already liked by the user")
        void removesLikeWhenForumWasAlreadyLiked() {
            forum.getLikedBy().add(author);

            when(forumRepository.findById("1")).thenReturn(forum);
            when(accountRepository.findById(accountId.toString())).thenReturn(author);
            when(forumRepository.save(forum)).thenReturn(forum);

            LikeResponse result = forumService.toggleLike("1", jwt);

            assertAll("remove like",
                    () -> assertNotNull(result, "result must not be null"),
                    () -> assertFalse(result.isLiked(), "liked should be false after removing"),
                    () -> assertEquals(0, result.getLikeCount(), "like count should be 0")
            );
        }

        /** A deleted forum should throw ResourceNotFoundException, not accept likes. */
        @Test
        @DisplayName("throws ResourceNotFoundException when the forum has been deleted")
        void throwsForDeletedForum() {
            forum.setDeleted(true);
            when(forumRepository.findById("1")).thenReturn(forum);

            assertThrows(com.sem3_5.elections.exceptions.ResourceNotFoundException.class,
                    () -> forumService.toggleLike("1", jwt),
                    "a deleted forum should throw ResourceNotFoundException");
        }
    }

    // deleteForum

    @Nested
    @DisplayName("deleteForum")
    class DeleteForum {

        /** The owner deleting their forum should set the deleted flag and save, not hard-delete. */
        @Test
        @DisplayName("soft-deletes the forum when called by the forum owner")
        void softDeletesByOwner() {
            when(forumRepository.findById("1")).thenReturn(forum);
            when(forumRepository.save(forum)).thenReturn(forum);
            when(forumMapper.toResponse(forum)).thenReturn(forumResponse);

            JWToken ownerJwt = new JWToken("owner", accountId, "USER");
            ForumResponse result = forumService.deleteForum("1", ownerJwt);

            assertAll("soft delete",
                    () -> assertNotNull(result, "result must not be null"),
                    () -> assertTrue(forum.isDeleted(), "forum deleted flag should be set")
            );
            verify(forumRepository).save(forum);
            verify(forumRepository, never()).deleteById(any());
        }

        /** An admin deleting a forum should call deleteById, not save. */
        @Test
        @DisplayName("hard-deletes the forum when called by an admin")
        void hardDeletesByAdmin() {
            when(forumRepository.findById("1")).thenReturn(forum);
            when(forumMapper.toResponse(forum)).thenReturn(forumResponse);

            JWToken adminJwt = new JWToken("admin", UUID.randomUUID(), "ADMIN");
            forumService.deleteForum("1", adminJwt);

            verify(forumRepository).deleteById("1");
            verify(forumRepository, never()).save(any());
        }

        /** Throws ResourceNotFoundException when the forum ID does not exist. */
        @Test
        @DisplayName("throws ResourceNotFoundException when the forum ID does not exist")
        void throwsForUnknownId() {
            when(forumRepository.findById("999")).thenReturn(null);

            assertThrows(com.sem3_5.elections.exceptions.ResourceNotFoundException.class,
                    () -> forumService.deleteForum("999", jwt),
                    "an unknown forum id should throw ResourceNotFoundException");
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
