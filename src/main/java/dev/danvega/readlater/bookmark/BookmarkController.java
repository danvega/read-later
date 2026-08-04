package dev.danvega.readlater.bookmark;

import jakarta.validation.Valid;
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
    public List<Bookmark> findAll(@RequestParam(defaultValue = "false") boolean unread) {
        return service.findAll(unread);
    }

    @GetMapping(params = "tag")
    public List<Bookmark> findByTag(@RequestParam String tag) {
        return service.findByTag(tag);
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
    public ImportResult importCsv(@RequestBody String csv) {
        return new ImportResult(service.importCsv(csv));
    }

    @PatchMapping("/{id}/read")
    public Bookmark markRead(@PathVariable Long id) {
        return service.markRead(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    public record CreateBookmarkRequest(@NotBlank String url, String title, String tags) {
    }

    public record ImportResult(int imported) {
    }
}
