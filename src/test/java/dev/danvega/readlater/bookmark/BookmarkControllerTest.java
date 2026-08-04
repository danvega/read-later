package dev.danvega.readlater.bookmark;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebMvcTest(BookmarkController.class)
class BookmarkControllerTest {

    @Autowired
    MockMvcTester mvc;

    @MockitoBean
    BookmarkService service;

    @Test
    void shouldReturnBookmarks() {
        var bookmark = new Bookmark(1L, "https://spring.io", "Spring", "java,spring", false, false, Instant.now());
        when(service.findAll(false, 0, 20)).thenReturn(List.of(bookmark));

        assertThat(mvc.get().uri("/api/bookmarks"))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$[0].title").isEqualTo("Spring");
    }

    @Test
    void shouldCreateBookmark() {
        var bookmark = new Bookmark(1L, "https://spring.io", "Spring", null, false, false, Instant.now());
        when(service.create(any(), any(), any())).thenReturn(bookmark);

        assertThat(mvc.post().uri("/api/bookmarks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"url": "https://spring.io", "title": "Spring"}
                        """))
                .hasStatus(201);
    }
}
