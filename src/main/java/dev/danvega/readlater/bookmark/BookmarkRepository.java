package dev.danvega.readlater.bookmark;

import org.springframework.data.repository.ListCrudRepository;

import java.util.List;

public interface BookmarkRepository extends ListCrudRepository<Bookmark, Long> {

    List<Bookmark> findByReadFalse();
}
