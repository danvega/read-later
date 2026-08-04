package dev.danvega.readlater.bookmark;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class DuplicateBookmarkException extends RuntimeException {

    public DuplicateBookmarkException(String url, Throwable cause) {
        super("Bookmark already exists for url: " + url, cause);
    }
}
