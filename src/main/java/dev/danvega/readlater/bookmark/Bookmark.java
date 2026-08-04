package dev.danvega.readlater.bookmark;

import org.springframework.data.annotation.Id;

import java.time.Instant;

public record Bookmark(
        @Id Long id,
        String url,
        String title,
        String tags,
        boolean read,
        boolean archived,
        Instant createdAt) {

    public Bookmark markRead() {
        return new Bookmark(id, url, title, tags, true, archived, createdAt);
    }

    public Bookmark archive() {
        return new Bookmark(id, url, title, tags, read, true, createdAt);
    }

    public Bookmark unarchive() {
        return new Bookmark(id, url, title, tags, read, false, createdAt);
    }
}
