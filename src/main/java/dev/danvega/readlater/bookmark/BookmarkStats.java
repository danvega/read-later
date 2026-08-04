package dev.danvega.readlater.bookmark;

import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

// unread matches the ?unread=true list: not read and not archived
public record BookmarkStats(long total, long unread, long archived) {

    static class Mapper implements RowMapper<BookmarkStats> {

        @Override
        public BookmarkStats mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new BookmarkStats(rs.getLong("total"), rs.getLong("unread"), rs.getLong("archived"));
        }
    }
}
