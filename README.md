# read-later

A tiny read-later bookmark API — the companion repo for the **Steps of AI Adoption** video.

📺 Watch the video: _coming soon_

This app is deliberately small: one entity, a REST API, a service layer. The app is not the point —
it's the codebase we use to climb [Boris Cherny's Steps of AI Adoption](https://x.com/bcherny/status/2077929379661844559),
from copy-pasting out of a chat window to a trusted parallel fleet. Each step is a branch. Every
branch README answers the same three questions: where you are, what the bottleneck is, and what
you build to move up.

## The ladder

| Branch | Step | The bottleneck there |
|--------|------|----------------------|
| `step-00-gated` | Step 0 — Gated | You are the transport layer between a chat window and the repo |
| `step-01-assisted` | Step 1 — Assisted | Your attention: one agent, and you verify everything (this branch ends by building the verify loop that unlocks Step 2) |
| `step-02-parallel` | Step 2 — Parallel | Reviewing output: the fleet writes more than you can read, so the gates do the first pass |
| `step-03-autonomy` | Step 3 — Supervised autonomy | Trust in the loop: work happens while nobody watches |

Step 4 (AI-native: steering by intent, agents kicking off agents) has no branch. We're not
there yet, and that's the honest part of the map.

`main` holds the finished code. Each branch holds the app as it stood at the end of that step.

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
git switch step-00-gated   # start where the video starts
./mvnw verify              # green on every branch — that's the rule
```

You are not behind. You are at a step. Find the branch that matches how you work with AI today,
read its bottleneck, and build what it says to move up. The ladder is a map, not a scoreboard.
