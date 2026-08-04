# CLAUDE.md

read-later is a small Spring Boot 4 bookmark API. Java 25, Maven, Postgres via Docker Compose.

## Definition of done

A change is done when `./mvnw verify` passes. Run it before you say you are finished.
If it fails, fix the failure. Never skip, disable, or weaken a test to get to green.
When it is green, have a fresh subagent review your diff adversarially and address
what it finds. Then commit with a clear message.

No branch merges without an automated code review pass. The reviewer is a separate
agent that did not write the change.

## Conventions

- Everything bookmark-related lives in the `bookmark` package.
- Never edit TODO.md in a worktree. Check an item off on the branch you integrate on,
  only after the change has landed there.
- Tags are a comma-separated string with no spaces (example: `java,spring`).
- Every new endpoint gets coverage in `BookmarkApiIntegrationTest` against real Postgres.
- Flyway migrations: next version = highest existing + 1. Never edit an applied migration.
