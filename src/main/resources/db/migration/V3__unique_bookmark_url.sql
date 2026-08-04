-- Existing duplicates would block the constraint. Keep the newest row for each
-- url: it reflects the user's latest intent (a re-bookmarked url is likely
-- unread and active, the old copy read or archived). The older copies are
-- deleted for good.
DELETE FROM bookmark a
    USING bookmark b
    WHERE a.url = b.url AND a.id < b.id;

ALTER TABLE bookmark ADD CONSTRAINT bookmark_url_unique UNIQUE (url);
