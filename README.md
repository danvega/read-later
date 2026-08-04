# Step 3: Supervised autonomy

> The read-later companion repo for the **Steps of AI Adoption** video.
> Watch the video: _coming soon_.
> Previous: `step-02-parallel`

## Where you are

Nobody watched the agent work. The last three backlog items (pagination, duplicate
detection, and a stats endpoint) landed as a loop: pick up a TODO item, build it, get
`./mvnw verify` green, pass an independent review, tick the box, take the next one.
Look at the history on this branch. Every feature commit is followed by its check-off.

You still supervise, but at the edges. You wrote the backlog, you own the gates, and
you read the results when you come back. You are no longer in the loop for each change.

## The bottleneck

Trust in the loop. The gates are the only reviewer in the room, so the loop is exactly
as good as the gates: honest tests, a real database, an adversarial review, CI as the
floor. Weak gates here don't slow you down, they ship bugs quietly. The other limit is
the backlog itself. The loop can land work, but it can't decide what is worth building.

## Moving to Step 4

Step 4 is AI-native: steering by intent, agents kicking off agents. This repo has no
branch for it. We're not there yet, and that's the honest part of the map.

Two things would have to be true first: gates you trust more than your own review, and
a backlog written as intent instead of implementation slices.

## Run it

```bash
./mvnw spring-boot:run
```

```bash
# newest first, one page at a time
curl "localhost:8080/api/bookmarks?page=0&size=10"

# counts: total, unread, archived
curl localhost:8080/api/bookmarks/stats

# posting a url that already exists returns 409
curl -X POST localhost:8080/api/bookmarks \
  -H "Content-Type: application/json" \
  -d '{"url": "https://spring.io/blog", "title": "Spring Blog"}'
```

## Verify it

```bash
./mvnw verify   # 30 tests, real Postgres, Docker required
```
