package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.ForumRequest;
import com.sem3_5.elections.dto.ForumResponse;
import com.sem3_5.elections.dto.LikeResponse;
import com.sem3_5.elections.dto.PagedResponse;
import com.sem3_5.elections.mapper.ForumMapper;
import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.model.Forum;
import com.sem3_5.elections.repository.AccountRepository;
import com.sem3_5.elections.repository.ForumRepository;
import com.sem3_5.elections.repository.PartyRepository;
import com.sem3_5.elections.security.JWToken;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ForumServiceTest {

    @Mock private ForumRepository forumRepository;
    @Mock private ForumMapper forumMapper;
    @Mock private AccountRepository accountRepository;
    @Mock private EmailService emailService;
    @Mock private PartyFollowService partyFollowService;
    @Mock private NotificationService notificationService;
    @Mock private PartyRepository partyRepository;
    @Mock private UserFollowService userFollowService;

    @InjectMocks
    private ForumService forumService;

    private UUID accountId;
    private Account author;
    private Forum forum;
    private ForumResponse forumResponse;
    private JWToken jwt;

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
        forum.setElectionId("TK2023");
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

    // ── getAllForums ───────────────────────────────────────────────────────────

    @Test
    void getAllForums_returnsOnlyActiveForums() {
        Forum deletedForum = new Forum();
        deletedForum.setDeleted(true);
        deletedForum.setLikedBy(new HashSet<>());

        Forum reportedForum = new Forum();
        reportedForum.setDeleted(false);
        reportedForum.setReported(5); // above threshold
        reportedForum.setLikedBy(new HashSet<>());

        when(forumRepository.findAll()).thenReturn(List.of(forum, deletedForum, reportedForum));
        when(forumMapper.toResponse(forum)).thenReturn(forumResponse);

        List<ForumResponse> result = forumService.getAllForums(null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(1L);
    }

    @Test
    void getAllForums_withJwt_setsLikedByMe() {
        forum.getLikedBy().add(author);

        ForumResponse responseWithLike = ForumResponse.builder()
                .id(1L).title("Test").description("Desc").type("Sociaal")
                .electionId("TK2023").dateCreated(LocalDateTime.now())
                .likeCount(1).likedByMe(false).build();

        when(forumRepository.findAll()).thenReturn(List.of(forum));
        when(forumMapper.toResponse(forum)).thenReturn(responseWithLike);

        List<ForumResponse> result = forumService.getAllForums(jwt);

        assertThat(result.get(0).isLikedByMe()).isTrue();
    }

    // ── getForumById ──────────────────────────────────────────────────────────

    @Test
    void getForumById_existingId_returnsForumAndIncrementsViewCount() {
        when(forumRepository.findById("1")).thenReturn(forum);
        when(forumMapper.toResponse(forum)).thenReturn(forumResponse);
        when(forumRepository.save(forum)).thenReturn(forum);

        ForumResponse result = forumService.getForumById("1", null);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(forumRepository).save(forum); // view count incremented
    }

    @Test
    void getForumById_deletedForum_returnsNull() {
        forum.setDeleted(true);
        when(forumRepository.findById("1")).thenReturn(forum);

        ForumResponse result = forumService.getForumById("1", null);

        assertThat(result).isNull();
    }

    @Test
    void getForumById_unknownId_returnsNull() {
        when(forumRepository.findById("999")).thenReturn(null);

        ForumResponse result = forumService.getForumById("999", null);

        assertThat(result).isNull();
    }

    // ── getForumsPaged ────────────────────────────────────────────────────────

    @Test
    void getForumsPaged_returnsPagedResponse() {
        when(forumRepository.findPaged(isNull(), isNull(), isNull(), eq("TK2023"), eq("newest"), eq(0), eq(10)))
                .thenReturn(List.of(forum));
        when(forumRepository.countFiltered(isNull(), isNull(), isNull(), eq("TK2023")))
                .thenReturn(1L);
        when(forumMapper.toResponse(forum)).thenReturn(forumResponse);

        PagedResponse<ForumResponse> result = forumService.getForumsPaged(
                null, null, null, "TK2023", "newest", 0, 10, null);

        assertThat(result.content()).hasSize(1);
        assertThat(result.totalElements()).isEqualTo(1L);
        assertThat(result.totalPages()).isEqualTo(1);
        assertThat(result.page()).isEqualTo(0);
    }

    @Test
    void getForumsPaged_withSearch_passesSearchToRepository() {
        when(forumRepository.findPaged(eq("AOW"), isNull(), isNull(), isNull(), eq("newest"), eq(0), eq(10)))
                .thenReturn(List.of(forum));
        when(forumRepository.countFiltered(eq("AOW"), isNull(), isNull(), isNull()))
                .thenReturn(1L);
        when(forumMapper.toResponse(forum)).thenReturn(forumResponse);

        PagedResponse<ForumResponse> result = forumService.getForumsPaged(
                "AOW", null, null, null, "newest", 0, 10, null);

        assertThat(result.content()).hasSize(1);
        verify(forumRepository).findPaged(eq("AOW"), isNull(), isNull(), isNull(), eq("newest"), eq(0), eq(10));
    }

    @Test
    void getForumsPaged_emptyResult_returnsZeroTotalPages() {
        when(forumRepository.findPaged(any(), any(), any(), any(), any(), anyInt(), anyInt()))
                .thenReturn(List.of());
        when(forumRepository.countFiltered(any(), any(), any(), any()))
                .thenReturn(0L);

        PagedResponse<ForumResponse> result = forumService.getForumsPaged(
                null, null, null, null, "newest", 0, 10, null);

        assertThat(result.content()).isEmpty();
        assertThat(result.totalElements()).isEqualTo(0L);
        assertThat(result.totalPages()).isEqualTo(0);
    }

    // ── createForum ───────────────────────────────────────────────────────────

    @Test
    void createForum_validRequest_returnsSavedForum() {
        ForumRequest request = new ForumRequest();
        request.setTitle("Nieuw forum");
        request.setDescription("Beschrijving");
        request.setType("Politiek");
        request.setElectionId("TK2023");

        when(accountRepository.findById(accountId.toString())).thenReturn(author);
        when(forumMapper.toEntity(request)).thenReturn(forum);
        when(forumRepository.save(forum)).thenReturn(forum);
        when(forumMapper.toResponse(forum)).thenReturn(forumResponse);
        when(userFollowService.getFollowerIds(any())).thenReturn(List.of());

        ForumResponse result = forumService.createForum(request, jwt);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(forumRepository).save(forum);
    }

    @Test
    void createForum_unknownAccount_returnsNull() {
        ForumRequest request = new ForumRequest();
        request.setTitle("Test");
        request.setDescription("Test");
        request.setType("Politiek");
        request.setElectionId("TK2023");

        when(accountRepository.findById(accountId.toString())).thenReturn(null);

        ForumResponse result = forumService.createForum(request, jwt);

        assertThat(result).isNull();
        verify(forumRepository, never()).save(any());
    }

    // ── toggleLike ────────────────────────────────────────────────────────────

    @Test
    void toggleLike_unlikedForum_addsLike() {
        when(forumRepository.findById("1")).thenReturn(forum);
        when(accountRepository.findById(accountId.toString())).thenReturn(author);
        when(forumRepository.save(forum)).thenReturn(forum);

        LikeResponse result = forumService.toggleLike("1", jwt);

        assertThat(result).isNotNull();
        assertThat(result.isLiked()).isTrue();
        assertThat(result.getLikeCount()).isEqualTo(1);
    }

    @Test
    void toggleLike_alreadyLikedForum_removesLike() {
        forum.getLikedBy().add(author); // already liked

        when(forumRepository.findById("1")).thenReturn(forum);
        when(accountRepository.findById(accountId.toString())).thenReturn(author);
        when(forumRepository.save(forum)).thenReturn(forum);

        LikeResponse result = forumService.toggleLike("1", jwt);

        assertThat(result).isNotNull();
        assertThat(result.isLiked()).isFalse();
        assertThat(result.getLikeCount()).isEqualTo(0);
    }

    @Test
    void toggleLike_deletedForum_returnsNull() {
        forum.setDeleted(true);
        when(forumRepository.findById("1")).thenReturn(forum);

        LikeResponse result = forumService.toggleLike("1", jwt);

        assertThat(result).isNull();
    }

    // ── deleteForum ───────────────────────────────────────────────────────────

    @Test
    void deleteForum_byOwner_setsSoftDelete() {
        when(forumRepository.findById("1")).thenReturn(forum);
        when(forumRepository.save(forum)).thenReturn(forum);
        when(forumMapper.toResponse(forum)).thenReturn(forumResponse);

        JWToken ownerJwt = new JWToken("owner", accountId, "USER");
        ForumResponse result = forumService.deleteForum("1", ownerJwt);

        assertThat(result).isNotNull();
        assertThat(forum.isDeleted()).isTrue();
        verify(forumRepository).save(forum);
        verify(forumRepository, never()).deleteById(any());
    }

    @Test
    void deleteForum_byAdmin_hardDeletes() {
        when(forumRepository.findById("1")).thenReturn(forum);
        when(forumMapper.toResponse(forum)).thenReturn(forumResponse);

        JWToken adminJwt = new JWToken("admin", UUID.randomUUID(), "ADMIN");
        forumService.deleteForum("1", adminJwt);

        verify(forumRepository).deleteById("1");
        verify(forumRepository, never()).save(any());
    }

    @Test
    void deleteForum_unknownForum_returnsNull() {
        when(forumRepository.findById("999")).thenReturn(null);

        ForumResponse result = forumService.deleteForum("999", jwt);

        assertThat(result).isNull();
    }
}
