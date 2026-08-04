package dev.danvega.readlater.bookmark;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;

/**
 * The honest test suite: every endpoint against a real Postgres.
 * If ./mvnw verify is green, the API works. That is the whole guardrail.
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Testcontainers
class BookmarkApiIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:18");

    @LocalServerPort
    int port;

    @Autowired
    BookmarkRepository repository;

    RestTestClient client;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        client = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }

    @Test
    void createsABookmarkAndReadsItBack() {
        client.post().uri("/api/bookmarks")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new BookmarkController.CreateBookmarkRequest(
                        "https://spring.io/blog", "Spring Blog", "java,spring"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.title").isEqualTo("Spring Blog")
                .jsonPath("$.read").isEqualTo(false);

        client.get().uri("/api/bookmarks").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1);
    }

    @Test
    void tagSearchMatchesWholeTagsOnly() {
        // the test that would have caught the Step 1 bug:
        // tag=java must not match a bookmark tagged javascript
        create("https://spring.io", "Spring", "java,spring");
        create("https://developer.mozilla.org", "MDN", "javascript,web");

        client.get().uri("/api/bookmarks?tag=java").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].title").isEqualTo("Spring");
    }

    @Test
    void searchMatchesTitleCaseInsensitively() {
        create("https://spring.io/blog", "Spring Blog", "java,spring");
        create("https://developer.mozilla.org", "MDN", "javascript,web");

        client.get().uri("/api/bookmarks?q=SPRING").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].title").isEqualTo("Spring Blog");
    }

    @Test
    void searchMatchesUrl() {
        create("https://danvega.dev/blog", "My Blog", null);
        create("https://spring.io", "Spring", null);

        client.get().uri("/api/bookmarks?q=danvega").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].url").isEqualTo("https://danvega.dev/blog");
    }

    @Test
    void searchWinsWhenCombinedWithTagParam() {
        create("https://spring.io", "Spring", "java,spring");
        create("https://danvega.dev", "Dan's blog", "java");

        client.get().uri("/api/bookmarks?q=spring&tag=java").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].title").isEqualTo("Spring");
    }

    @Test
    void searchWithNoMatchesReturnsEmptyList() {
        create("https://spring.io", "Spring", null);

        client.get().uri("/api/bookmarks?q=kubernetes").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(0);
    }

    @Test
    void unreadFilterExcludesReadBookmarks() {
        create("https://spring.io", "Spring", null);
        create("https://danvega.dev", "Dan's blog", null);

        var id = repository.findAll().getFirst().id();
        client.patch().uri("/api/bookmarks/" + id + "/read").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.read").isEqualTo(true);

        client.get().uri("/api/bookmarks?unread=true").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1);
    }

    @Test
    void archivedBookmarkIsExcludedFromDefaultList() {
        create("https://spring.io", "Spring", null);
        create("https://danvega.dev", "Dan's blog", null);

        var id = repository.findAll().getFirst().id();
        client.post().uri("/api/bookmarks/" + id + "/archive").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.archived").isEqualTo(true);

        client.get().uri("/api/bookmarks").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1);

        client.get().uri("/api/bookmarks/" + id).exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.archived").isEqualTo(true);
    }

    @Test
    void unarchiveReturnsBookmarkToDefaultList() {
        create("https://spring.io", "Spring", null);
        var id = repository.findAll().getFirst().id();

        client.post().uri("/api/bookmarks/" + id + "/archive").exchange()
                .expectStatus().isOk();

        client.post().uri("/api/bookmarks/" + id + "/unarchive").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.archived").isEqualTo(false);

        client.get().uri("/api/bookmarks").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1);
    }

    @Test
    void archivedBookmarkIsExcludedFromUnreadList() {
        create("https://spring.io", "Spring", null);
        create("https://danvega.dev", "Dan's blog", null);

        var id = repository.findAll().getFirst().id();
        client.post().uri("/api/bookmarks/" + id + "/archive").exchange()
                .expectStatus().isOk();

        client.get().uri("/api/bookmarks?unread=true").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1);
    }

    @Test
    void archivingMissingBookmarkReturns404() {
        client.post().uri("/api/bookmarks/999/archive").exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void missingBookmarkReturns404() {
        client.get().uri("/api/bookmarks/999").exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void blankUrlIsRejected() {
        client.post().uri("/api/bookmarks")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new BookmarkController.CreateBookmarkRequest("", "No URL", null))
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void deletingABookmarkRemovesIt() {
        create("https://spring.io", "Spring", null);
        var id = repository.findAll().getFirst().id();

        client.delete().uri("/api/bookmarks/" + id).exchange()
                .expectStatus().isNoContent();

        client.get().uri("/api/bookmarks/" + id).exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void csvImportCreatesBookmarksAndReportsCount() {
        var csv = """
                https://spring.io/blog,Spring Blog,java,spring
                https://danvega.dev,Dan's blog,java
                https://news.ycombinator.com,Hacker News,
                """;

        client.post().uri("/api/bookmarks/import")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.imported").isEqualTo(3);

        client.get().uri("/api/bookmarks").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(3);
    }

    @Test
    void csvImportKeepsEverythingAfterTheSecondCommaAsTags() {
        client.post().uri("/api/bookmarks/import")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body("https://spring.io/blog,Spring Blog,java,spring,web")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.imported").isEqualTo(1);

        client.get().uri("/api/bookmarks?tag=spring").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].tags").isEqualTo("java,spring,web");
    }

    @Test
    void csvImportNormalizesSpacesAroundTags() {
        client.post().uri("/api/bookmarks/import")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body("https://spring.io/blog,Spring Blog,java, spring")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.imported").isEqualTo(1);

        client.get().uri("/api/bookmarks?tag=spring").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].tags").isEqualTo("java,spring");
    }

    @Test
    void csvImportSkipsHeaderAndBlankLines() {
        var csv = """
                url,title,tags
                https://spring.io/blog,Spring Blog,java

                https://danvega.dev,Dan's blog,java
                """;

        client.post().uri("/api/bookmarks/import")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.imported").isEqualTo(2);
    }

    @Test
    void statsReportsTotalUnreadAndArchivedCounts() {
        create("https://spring.io", "Spring", null);
        create("https://danvega.dev", "Dan's blog", null);
        create("https://news.ycombinator.com", "Hacker News", null);

        client.patch().uri("/api/bookmarks/" + idOf("https://spring.io") + "/read").exchange()
                .expectStatus().isOk();
        client.post().uri("/api/bookmarks/" + idOf("https://danvega.dev") + "/archive").exchange()
                .expectStatus().isOk();

        // the archived bookmark is unread but must not count as unread
        client.get().uri("/api/bookmarks/stats").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.total").isEqualTo(3)
                .jsonPath("$.unread").isEqualTo(1)
                .jsonPath("$.archived").isEqualTo(1);
    }

    @Test
    void statsOnEmptyDatabaseReturnsZeros() {
        client.get().uri("/api/bookmarks/stats").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.total").isEqualTo(0)
                .jsonPath("$.unread").isEqualTo(0)
                .jsonPath("$.archived").isEqualTo(0);
    }

    @Test
    void creatingDuplicateUrlReturns409() {
        create("https://spring.io/blog", "Spring Blog", "java,spring");

        client.post().uri("/api/bookmarks")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new BookmarkController.CreateBookmarkRequest(
                        "https://spring.io/blog", "Same url again", null))
                .exchange()
                .expectStatus().isEqualTo(409);

        client.get().uri("/api/bookmarks").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].title").isEqualTo("Spring Blog");
    }

    @Test
    void csvImportSkipsDuplicateUrls() {
        create("https://spring.io/blog", "Spring Blog", null);

        var csv = """
                https://spring.io/blog,Already bookmarked,
                https://danvega.dev,Dan's blog,java
                https://danvega.dev,Duplicate inside the file,
                """;

        client.post().uri("/api/bookmarks/import")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.imported").isEqualTo(1)
                .jsonPath("$.skipped").isEqualTo(2);

        // newest first: the imported row, then the pre-existing one, both untouched
        client.get().uri("/api/bookmarks").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(2)
                .jsonPath("$[0].title").isEqualTo("Dan's blog")
                .jsonPath("$[1].title").isEqualTo("Spring Blog");
    }

    @Test
    void paginationReturnsNewestFirst() {
        create("https://spring.io", "First", null);
        create("https://danvega.dev", "Second", null);
        create("https://news.ycombinator.com", "Third", null);

        client.get().uri("/api/bookmarks?page=0&size=2").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(2)
                .jsonPath("$[0].title").isEqualTo("Third")
                .jsonPath("$[1].title").isEqualTo("Second");

        client.get().uri("/api/bookmarks?page=1&size=2").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].title").isEqualTo("First");
    }

    @Test
    void pageBeyondTheEndReturnsEmptyList() {
        create("https://spring.io", "Spring", null);

        client.get().uri("/api/bookmarks?page=5&size=2").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(0);
    }

    @Test
    void paginationCombinesWithUnreadFilter() {
        create("https://spring.io", "Spring", null);
        create("https://danvega.dev", "Dan's blog", null);

        var id = repository.findAll().getFirst().id();
        client.patch().uri("/api/bookmarks/" + id + "/read").exchange()
                .expectStatus().isOk();

        client.get().uri("/api/bookmarks?unread=true&page=0&size=1").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].title").isEqualTo("Dan's blog");
    }

    @Test
    void defaultListIsCappedAtTwentyNewestFirst() {
        for (int i = 1; i <= 21; i++) {
            repository.save(new Bookmark(
                    null, "https://example.com/" + i, "Bookmark " + i, null, false, false, Instant.now()));
        }

        client.get().uri("/api/bookmarks").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(20)
                .jsonPath("$[0].title").isEqualTo("Bookmark 21");
    }

    @Test
    void negativePageIsRejected() {
        client.get().uri("/api/bookmarks?page=-1").exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void zeroSizeIsRejected() {
        client.get().uri("/api/bookmarks?size=0").exchange()
                .expectStatus().isBadRequest();
    }

    private Long idOf(String url) {
        return repository.findAll().stream()
                .filter(bookmark -> bookmark.url().equals(url))
                .findFirst()
                .orElseThrow()
                .id();
    }

    private void create(String url, String title, String tags) {
        client.post().uri("/api/bookmarks")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new BookmarkController.CreateBookmarkRequest(url, title, tags))
                .exchange()
                .expectStatus().isCreated();
    }
}
