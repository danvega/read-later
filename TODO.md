# Backlog

Each item is a separable slice: its own migration (if needed), service methods, endpoints,
and integration tests. Done means `./mvnw verify` is green. These become GitHub issues once
the repo is public.

- [x] Archive bookmarks: `POST /api/bookmarks/{id}/archive` and `/unarchive`; archived
      bookmarks are excluded from the default list
- [x] Full-text search: `GET /api/bookmarks?q=spring` matches against title and url
- [x] CSV import: `POST /api/bookmarks/import` accepts a CSV body of `url,title,tags` rows
      and reports how many were imported
- [x] Pagination: `page` and `size` params on `GET /api/bookmarks`, newest first
- [x] Duplicate detection: creating a bookmark with a url that already exists returns 409
- [ ] Stats endpoint: `GET /api/bookmarks/stats` returns total, unread, and archived counts
