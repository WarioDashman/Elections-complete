package com.sem3_5.elections.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sem3_5.elections.config.APIConfig;
import com.sem3_5.elections.dto.ForumRequest;
import com.sem3_5.elections.dto.ForumResponse;
import com.sem3_5.elections.dto.PagedResponse;
import com.sem3_5.elections.security.JWToken;
import com.sem3_5.elections.service.IForumService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ForumController.class)
class ForumControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IForumService forumService;

    // Mock the security config so the JWT filter doesn't block test requests
    @MockitoBean
    private APIConfig apiConfig;

    private ForumResponse sampleForum;
    private JWToken sampleJwt;

    @BeforeEach
    void setUp() {
        // Make no paths secured in tests — we inject JWToken via requestAttr instead
        when(apiConfig.getSecuredMethodPaths()).thenReturn(Map.of());
        when(apiConfig.getIssuer()).thenReturn("test");
        when(apiConfig.getPassphrase()).thenReturn("test-passphrase");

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

    // ── GET /forums (paginated) ───────────────────────────────────────────────

    @Test
    void getForums_returnsPagedResponse() throws Exception {
        PagedResponse<ForumResponse> page = PagedResponse.of(List.of(sampleForum), 0, 10, 1L);
        when(forumService.getForumsPaged(any(), any(), any(), any(), any(), anyInt(), anyInt(), any()))
                .thenReturn(page);

        mockMvc.perform(get("/forums"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Wat vind jij van de AOW-leeftijd?"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.page").value(0));
    }

    @Test
    void getForums_withSearchAndSortParams_passesThemToService() throws Exception {
        PagedResponse<ForumResponse> page = PagedResponse.of(List.of(), 0, 10, 0L);
        when(forumService.getForumsPaged(eq("AOW"), isNull(), isNull(), eq("TK2023"), eq("replies"), eq(0), eq(10), any()))
                .thenReturn(page);

        mockMvc.perform(get("/forums")
                        .param("search", "AOW")
                        .param("electionId", "TK2023")
                        .param("sort", "replies")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void getForums_emptyResult_returnsEmptyContent() throws Exception {
        PagedResponse<ForumResponse> page = PagedResponse.of(List.of(), 0, 10, 0L);
        when(forumService.getForumsPaged(any(), any(), any(), any(), any(), anyInt(), anyInt(), any()))
                .thenReturn(page);

        mockMvc.perform(get("/forums"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.totalPages").value(0));
    }

    // ── GET /forums/{id} ──────────────────────────────────────────────────────

    @Test
    void getForumById_existingId_returnsForum() throws Exception {
        when(forumService.getForumById(eq("1"), any())).thenReturn(sampleForum);

        mockMvc.perform(get("/forums/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Wat vind jij van de AOW-leeftijd?"))
                .andExpect(jsonPath("$.type").value("Sociaal"))
                .andExpect(jsonPath("$.replyCount").value(5))
                .andExpect(jsonPath("$.likeCount").value(12));
    }

    @Test
    void getForumById_unknownId_returns404() throws Exception {
        when(forumService.getForumById(eq("999"), any())).thenReturn(null);

        mockMvc.perform(get("/forums/999"))
                .andExpect(status().isNotFound());
    }

    // ── POST /forums ──────────────────────────────────────────────────────────

    @Test
    void createForum_validRequest_returns201() throws Exception {
        ForumRequest request = new ForumRequest();
        request.setTitle("Nieuw forum");
        request.setDescription("Dit is een test forum over politiek.");
        request.setType("Politiek");
        request.setElectionId("TK2023");

        when(forumService.createForum(any(), any())).thenReturn(sampleForum);

        mockMvc.perform(post("/forums")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .requestAttr(JWToken.JWT_ATTRIBUTE_NAME, sampleJwt))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void createForum_missingTitle_returns400() throws Exception {
        ForumRequest request = new ForumRequest();
        // title intentionally missing
        request.setDescription("Beschrijving");
        request.setType("Politiek");
        request.setElectionId("TK2023");

        mockMvc.perform(post("/forums")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .requestAttr(JWToken.JWT_ATTRIBUTE_NAME, sampleJwt))
                .andExpect(status().isBadRequest());
    }

    // ── POST /forums/{id}/like ────────────────────────────────────────────────

    @Test
    void toggleLike_existingForum_returnsUpdatedCount() throws Exception {
        when(forumService.toggleLike(eq("1"), any()))
                .thenReturn(new com.sem3_5.elections.dto.LikeResponse(13, true));

        mockMvc.perform(post("/forums/1/like")
                        .requestAttr(JWToken.JWT_ATTRIBUTE_NAME, sampleJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.likeCount").value(13))
                .andExpect(jsonPath("$.liked").value(true));
    }

    @Test
    void toggleLike_unknownForum_returns404() throws Exception {
        when(forumService.toggleLike(eq("999"), any())).thenReturn(null);

        mockMvc.perform(post("/forums/999/like")
                        .requestAttr(JWToken.JWT_ATTRIBUTE_NAME, sampleJwt))
                .andExpect(status().isNotFound());
    }

    // ── PUT /forums/{id} ──────────────────────────────────────────────────────

    @Test
    void updateForum_validRequest_returnsUpdatedForum() throws Exception {
        ForumRequest request = new ForumRequest();
        request.setTitle("Aangepaste titel");
        request.setDescription("Aangepaste beschrijving.");
        request.setType("Politiek");
        request.setElectionId("TK2023");

        ForumResponse updated = ForumResponse.builder()
                .id(1L).title("Aangepaste titel").description("Aangepaste beschrijving.")
                .type("Politiek").electionId("TK2023").dateCreated(LocalDateTime.now())
                .build();

        when(forumService.updateForum(eq("1"), any(), any())).thenReturn(updated);

        mockMvc.perform(put("/forums/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .requestAttr(JWToken.JWT_ATTRIBUTE_NAME, sampleJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Aangepaste titel"));
    }

    @Test
    void updateForum_unknownId_returns404() throws Exception {
        ForumRequest request = new ForumRequest();
        request.setTitle("Titel");
        request.setDescription("Beschrijving");
        request.setType("Politiek");
        request.setElectionId("TK2023");

        when(forumService.updateForum(eq("999"), any(), any())).thenReturn(null);

        mockMvc.perform(put("/forums/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .requestAttr(JWToken.JWT_ATTRIBUTE_NAME, sampleJwt))
                .andExpect(status().isNotFound());
    }

    // ── DELETE /forums/{id} ───────────────────────────────────────────────────

    @Test
    void deleteForum_existingForum_returnsDeletedForum() throws Exception {
        when(forumService.deleteForum(eq("1"), any())).thenReturn(sampleForum);

        mockMvc.perform(delete("/forums/1")
                        .requestAttr(JWToken.JWT_ATTRIBUTE_NAME, sampleJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void deleteForum_unknownId_returns404() throws Exception {
        when(forumService.deleteForum(eq("999"), any())).thenReturn(null);

        mockMvc.perform(delete("/forums/999")
                        .requestAttr(JWToken.JWT_ATTRIBUTE_NAME, sampleJwt))
                .andExpect(status().isNotFound());
    }
}
