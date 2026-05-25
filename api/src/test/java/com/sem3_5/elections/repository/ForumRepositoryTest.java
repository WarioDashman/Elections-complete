package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.model.Forum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Repository slice test — uses H2 in-memory database.
 * Verifies pagination, filtering, and counting logic in ForumRepository.
 */
@DataJpaTest
@Import(ForumRepository.class)
class ForumRepositoryTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private ForumRepository forumRepository;

    private Account author;

    @BeforeEach
    void setUp() {
        author = new Account();
        author.setName("Test Gebruiker");
        author.setEmail("test@example.com");
        author.setHashedPassword("hashed");
        author = em.persist(author);

        // Forum 1 — active, TK2023, type Sociaal
        persistForum("AOW discussie", "Over de AOW-leeftijd", "Sociaal", "TK2023", author, false, 0);
        // Forum 2 — active, TK2023, type Politiek
        persistForum("Formatie 2023", "Over de coalitievorming", "Politiek", "TK2023", author, false, 0);
        // Forum 3 — active, TK2021, type Sociaal
        persistForum("Wonen in 2021", "Over de woningmarkt", "Sociaal", "TK2021", author, false, 0);
        // Forum 4 — deleted, should never appear
        persistForum("Verwijderd forum", "Dit is verwijderd", "Politiek", "TK2023", author, true, 0);
        // Forum 5 — reported too many times, should never appear
        persistForum("Gemeld forum", "Dit is gemeld", "Politiek", "TK2023", author, false, 5);

        em.flush();
    }

    // ── findPaged ─────────────────────────────────────────────────────────────

    @Test
    void findPaged_noFilters_returnsOnlyActiveForums() {
        List<Forum> result = forumRepository.findPaged(null, null, null, null, "newest", 0, 10);

        // Expects 3 active forums (deleted + reported ones excluded)
        assertThat(result).hasSize(3);
    }

    @Test
    void findPaged_withElectionIdFilter_returnsOnlyMatchingForums() {
        List<Forum> result = forumRepository.findPaged(null, null, null, "TK2023", "newest", 0, 10);

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(f -> "TK2023".equals(f.getElectionId()));
    }

    @Test
    void findPaged_withTypeFilter_returnsOnlyMatchingType() {
        List<Forum> result = forumRepository.findPaged(null, "Sociaal", null, null, "newest", 0, 10);

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(f -> "Sociaal".equals(f.getType()));
    }

    @Test
    void findPaged_withSearchFilter_returnsMatchingByTitle() {
        List<Forum> result = forumRepository.findPaged("AOW", null, null, null, "newest", 0, 10);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).contains("AOW");
    }

    @Test
    void findPaged_withSearchFilter_isCaseInsensitive() {
        List<Forum> result = forumRepository.findPaged("aow", null, null, null, "newest", 0, 10);

        assertThat(result).hasSize(1);
    }

    @Test
    void findPaged_pageSize1_returnsOnlyOneResult() {
        List<Forum> result = forumRepository.findPaged(null, null, null, null, "newest", 0, 1);

        assertThat(result).hasSize(1);
    }

    @Test
    void findPaged_secondPage_returnsNextBatch() {
        List<Forum> page0 = forumRepository.findPaged(null, null, null, null, "newest", 0, 2);
        List<Forum> page1 = forumRepository.findPaged(null, null, null, null, "newest", 1, 2);

        assertThat(page0).hasSize(2);
        assertThat(page1).hasSize(1);
        // Pages should not overlap
        assertThat(page0).doesNotContainAnyElementsOf(page1);
    }

    @Test
    void findPaged_beyondLastPage_returnsEmptyList() {
        List<Forum> result = forumRepository.findPaged(null, null, null, null, "newest", 99, 10);

        assertThat(result).isEmpty();
    }

    @Test
    void findPaged_withAuthorFilter_returnsOnlyAuthorForums() {
        List<Forum> result = forumRepository.findPaged(null, null, author.getId(), null, "newest", 0, 10);

        assertThat(result).hasSize(3);
        assertThat(result).allMatch(f -> f.getAuthor().getId().equals(author.getId()));
    }

    // ── countFiltered ─────────────────────────────────────────────────────────

    @Test
    void countFiltered_noFilters_countsOnlyActiveForums() {
        long count = forumRepository.countFiltered(null, null, null, null);

        assertThat(count).isEqualTo(3L);
    }

    @Test
    void countFiltered_withElectionId_countsMatchingForums() {
        long count = forumRepository.countFiltered(null, null, null, "TK2023");

        assertThat(count).isEqualTo(2L);
    }

    @Test
    void countFiltered_withTypeAndElectionId_countsCorrectly() {
        long count = forumRepository.countFiltered(null, "Sociaal", null, "TK2023");

        assertThat(count).isEqualTo(1L);
    }

    @Test
    void countFiltered_withSearchThatMatchesNothing_returnsZero() {
        long count = forumRepository.countFiltered("xyznonexistent", null, null, null);

        assertThat(count).isEqualTo(0L);
    }

    // ── findById ──────────────────────────────────────────────────────────────

    @Test
    void findById_existingId_returnsForum() {
        Forum saved = persistForum("Lookup test", "Desc", "Politiek", "TK2023", author, false, 0);
        em.flush();

        Forum found = forumRepository.findById(saved.getId().toString());

        assertThat(found).isNotNull();
        assertThat(found.getTitle()).isEqualTo("Lookup test");
    }

    @Test
    void findById_unknownId_returnsNull() {
        Forum found = forumRepository.findById("999999");

        assertThat(found).isNull();
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private Forum persistForum(String title, String description, String type,
                                String electionId, Account author, boolean deleted, int reported) {
        Forum f = new Forum();
        f.setTitle(title);
        f.setDescription(description);
        f.setType(type);
        f.setElectionId(electionId);
        f.setAuthor(author);
        f.setDeleted(deleted);
        f.setReported(reported);
        f.setLikedBy(new HashSet<>());
        f.setDateCreated(LocalDateTime.now());
        return em.persist(f);
    }
}
