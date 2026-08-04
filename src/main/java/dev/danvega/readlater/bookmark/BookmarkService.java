package dev.danvega.readlater.bookmark;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class BookmarkService {

    private final BookmarkRepository repository;

    public BookmarkService(BookmarkRepository repository) {
        this.repository = repository;
    }

    public List<Bookmark> findAll(boolean unreadOnly) {
        return unreadOnly ? repository.findByReadFalseAndArchivedFalse() : repository.findByArchivedFalse();
    }

    public List<Bookmark> findByTag(String tag) {
        return repository.findByTag(tag);
    }

    public List<Bookmark> search(String query) {
        return repository.search(query);
    }

    public Bookmark findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new BookmarkNotFoundException(id));
    }

    public Bookmark create(String url, String title, String tags) {
        var effectiveTitle = (title == null || title.isBlank()) ? url : title;
        var bookmark = new Bookmark(null, url, effectiveTitle, tags, false, false, Instant.now());
        return repository.save(bookmark);
    }

    public Bookmark markRead(Long id) {
        return repository.save(findById(id).markRead());
    }

    public Bookmark archive(Long id) {
        return repository.save(findById(id).archive());
    }

    public Bookmark unarchive(Long id) {
        return repository.save(findById(id).unarchive());
    }

    public void delete(Long id) {
        repository.delete(findById(id));
    }
}
