package dev.danvega.readlater.bookmark;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookmarks")
public class BookmarkController {

    private final BookmarkService service;

    public BookmarkController(BookmarkService service) {
        this.service = service;
    }

    @GetMapping
    public List<Bookmark> findAll(@RequestParam(defaultValue = "false") boolean unread,
                                  @RequestParam(defaultValue = "0") @Min(0) int page,
                                  @RequestParam(defaultValue = "20") @Min(1) int size) {
        return service.findAll(unread, page, size);
    }

    @GetMapping(params = {"tag", "!q"})
    public List<Bookmark> findByTag(@RequestParam String tag) {
        return service.findByTag(tag);
    }

    @GetMapping(params = "q")
    public List<Bookmark> search(@RequestParam String q) {
        return service.search(q);
    }

    @GetMapping("/stats")
    public BookmarkStats stats() {
        return service.stats();
    }

    @GetMapping("/{id}")
    public Bookmark findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Bookmark create(@Valid @RequestBody CreateBookmarkRequest request) {
        return service.create(request.url(), request.title(), request.tags());
    }

    @PostMapping(value = "/import", consumes = {"text/csv", MediaType.TEXT_PLAIN_VALUE})
    public BookmarkService.ImportSummary importCsv(@RequestBody String csv) {
        return service.importCsv(csv);
    }

    @PatchMapping("/{id}/read")
    public Bookmark markRead(@PathVariable Long id) {
        return service.markRead(id);
    }

    @PostMapping("/{id}/archive")
    public Bookmark archive(@PathVariable Long id) {
        return service.archive(id);
    }

    @PostMapping("/{id}/unarchive")
    public Bookmark unarchive(@PathVariable Long id) {
        return service.unarchive(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    public record CreateBookmarkRequest(@NotBlank String url, String title, String tags) {
    }
}
