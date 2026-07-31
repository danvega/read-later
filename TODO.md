# Backlog

Each item is a separable slice: its own migration (if needed), service methods, endpoints,
and integration tests. Done means `./mvnw verify` is green. These become GitHub issues once
the repo is public.

- [ ] Archive bookmarks: `POST /api/bookmarks/{id}/archive` and `/unarchive`; archived
      bookmarks are excluded from the default list
- [ ] Full-text search: `GET /api/bookmarks?q=spring` matches against title and url
- [ ] CSV import: `POST /api/bookmarks/import` accepts a CSV body of `url,title,tags` rows
      and reports how many were imported
- [ ] Pagination: `page` and `size` params on `GET /api/bookmarks`, newest first
- [ ] Duplicate detection: creating a bookmark with a url that already exists returns 409
- [ ] Stats endpoint: `GET /api/bookmarks/stats` returns total, unread, and archived counts
