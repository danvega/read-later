package dev.danvega.readlater.bookmark;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;

import java.util.List;

public interface BookmarkRepository extends ListCrudRepository<Bookmark, Long> {

    List<Bookmark> findByReadFalse();

    @Query("SELECT * FROM bookmark WHERE tags LIKE '%' || :tag || '%'")
    List<Bookmark> findByTag(String tag);
}
