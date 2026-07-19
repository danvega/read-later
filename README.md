# read-later

A tiny read-later bookmark API — the companion repo for the **Steps of AI Adoption** video.

📺 Watch the video: _coming soon_

This app is deliberately small: one entity, a REST API, a service layer. The app is not the point —
it's the codebase we use to climb [Boris Cherny's Steps of AI Adoption](https://x.com/bcherny/status/2077929379661844559),
from one carefully-babysat AI agent to a trusted parallel fleet. Each step of the climb is a git tag,
so you can check out any point and follow along.

## The ladder

| Tag | Step | What changes |
|-----|------|--------------|
| `beat-0` | Starting point | The app as most codebases are: working, lightly tested, no guardrails |
| `beat-1-assisted` | Step 1 — Assisted | One agent, plan mode, a human reviewing every line |
| `beat-2-verify-loop` | The guardrail | An honest test suite + `./mvnw verify` — the agent can now check its own work |
| `beat-3-parallel` | Step 2 — Parallel | Three agents on worktrees behind automated review |
| `beat-4-loop` | Step 3 — Supervised autonomy | A loop works the backlog unattended |

## Running it

Requires Java 25+ and Docker (Postgres runs via Docker Compose, started automatically).

```bash
./mvnw spring-boot:run
```

The API lives at `http://localhost:8080/api/bookmarks`:

```bash
# save something to read later
curl -X POST localhost:8080/api/bookmarks \
  -H "Content-Type: application/json" \
  -d '{"url": "https://spring.io/blog", "title": "Spring Blog", "tags": "java,spring"}'

# what's still unread?
curl "localhost:8080/api/bookmarks?unread=true"

# mark it read
curl -X PATCH localhost:8080/api/bookmarks/1/read
```

## Following along

```bash
git checkout beat-0    # start where the video starts
./mvnw verify          # green at every tag — that's the rule
```
