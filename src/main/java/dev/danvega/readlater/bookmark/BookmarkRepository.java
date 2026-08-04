package dev.danvega.readlater.bookmark;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;

import java.util.List;

public interface BookmarkRepository extends ListCrudRepository<Bookmark, Long> {

    List<Bookmark> findByArchivedFalse(Pageable pageable);

    List<Bookmark> findByReadFalseAndArchivedFalse(Pageable pageable);

    @Query("SELECT * FROM bookmark WHERE :tag = ANY(string_to_array(tags, ','))")
    List<Bookmark> findByTag(String tag);

    @Query("SELECT * FROM bookmark WHERE title ILIKE '%' || :query || '%' OR url ILIKE '%' || :query || '%'")
    List<Bookmark> search(String query);
}
