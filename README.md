# read-later — Step 2: Parallel

> Companion repo for the **Steps of AI Adoption** video — [watch the video](VIDEO_LINK_PLACEHOLDER).
> Previous: `step-01-assisted` · Next: `step-03-autonomy`

## Where you are

One engineer orchestrating a small fleet. Three agents, each in its own git worktree,
built three features at the same time: archive, full-text search, and CSV import.
Auto-accept was on. Nobody read their keystrokes.

The gates did the first pass instead. CLAUDE.md makes "done" mean: `./mvnw verify` is
green against real Postgres, and a fresh subagent has adversarially reviewed the diff.
The human reviews final diffs (mostly the test changes), merges, and ticks the box.

Look at the history: three merges, zero conflicts. Separable tasks isolate merges.

## The bottleneck

Reviewing output. You write almost no code, but you sit between every finished task and
the branch: gate, merge, tick, repeat. You're also the one prompting and steering as you
juggle sessions. The fleet works in parallel; the integration still runs through you.

## Moving to Step 3

Stop being the person who kicks off and lands every task:

- Work is already broken into separable backlog items (TODO.md); the remaining three
  are still open on purpose.
- The gates already run without a human: verify, adversarial review, CI.
- So hand the backlog to a loop and leave the room. One agent, on this branch's
  successor, picks up an item, lands it green, ticks the box, and repeats, with nobody
  watching.

```bash
git switch step-03-autonomy
```

## Run it

```bash
./mvnw spring-boot:run
```

```bash
# search across title and url
curl "localhost:8080/api/bookmarks?q=spring"

# archive one
curl -X POST localhost:8080/api/bookmarks/1/archive

# import a few at once
curl -X POST localhost:8080/api/bookmarks/import \
  -H "Content-Type: text/csv" \
  -d 'https://spring.io/blog,Spring Blog,java,spring'
```

## Verify it

```bash
./mvnw verify   # 20 tests, real Postgres, Docker required
```
