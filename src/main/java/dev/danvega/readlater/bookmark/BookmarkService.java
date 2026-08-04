package dev.danvega.readlater.bookmark;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookmarkService {

    // id breaks ties when two bookmarks share a createdAt timestamp
    private static final Sort NEWEST_FIRST = Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));

    private final BookmarkRepository repository;

    public BookmarkService(BookmarkRepository repository) {
        this.repository = repository;
    }

    public List<Bookmark> findAll(boolean unreadOnly, int page, int size) {
        var pageable = PageRequest.of(page, size, NEWEST_FIRST);
        return unreadOnly
                ? repository.findByReadFalseAndArchivedFalse(pageable)
                : repository.findByArchivedFalse(pageable);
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
        try {
            return repository.save(bookmark);
        } catch (DuplicateKeyException e) {
            throw new DuplicateBookmarkException(url, e);
        }
    }

    // each create commits on its own; do not wrap this method in @Transactional,
    // the first duplicate would abort the transaction and fail the whole batch
    public ImportSummary importCsv(String csv) {
        if (csv == null || csv.isBlank()) {
            return new ImportSummary(0, 0);
        }
        int imported = 0;
        int skipped = 0;
        for (String line : csv.split("\\R")) {
            var trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.toLowerCase().startsWith("url,")) {
                continue;
            }
            // split on the first two commas only: everything after the second
            // comma is the tags value, which is itself comma-separated
            var parts = trimmed.split(",", 3);
            var url = parts[0].trim();
            if (url.isEmpty()) {
                continue;
            }
            var title = parts.length > 1 ? parts[1].trim() : "";
            var tags = parts.length > 2 ? normalizeTags(parts[2]) : null;
            try {
                create(url, title, tags);
                imported++;
            } catch (DuplicateBookmarkException e) {
                skipped++;
            }
        }
        return new ImportSummary(imported, skipped);
    }

    public record ImportSummary(int imported, int skipped) {
    }

    public BookmarkStats stats() {
        return repository.stats();
    }

    // tags are stored as a comma-separated string with no spaces
    private String normalizeTags(String raw) {
        var joined = Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(tag -> !tag.isEmpty())
                .collect(Collectors.joining(","));
        return joined.isEmpty() ? null : joined;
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
