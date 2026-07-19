package dev.danvega.readlater.bookmark;

import org.springframework.data.annotation.Id;

import java.time.Instant;

public record Bookmark(
        @Id Long id,
        String url,
        String title,
        String tags,
        boolean read,
        Instant createdAt) {

    public Bookmark markRead() {
        return new Bookmark(id, url, title, tags, true, createdAt);
    }
}
