# Step 1: Assisted

> The read-later companion repo for the **Steps of AI Adoption** video.
> Watch the video: _coming soon_.
> Previous: `step-00-gated` · Next: `step-02-parallel`

## Where you are

One engineer, one agent: a fast pair programmer. You run one session at a time, plan
mode on, and you review almost every change before it merges. A change that used to fill
an afternoon becomes something you finish between meetings.

The history on this branch tells the honest version. The agent added find-by-tag with a
`LIKE '%java%'` query, so searching `java` also matched `javascript`. No test caught it,
because no test covered the query. A human reading the diff caught it. The next commit
is the fix.

## The bottleneck

Your attention. The agent already took the typing; what it can't take yet is the
checking. You are the verification loop, and there is only one of you. Work is
synchronous: you sit and watch instead of moving to the next task. That's the ceiling
of this step, not a failure.

## Moving to Step 2

You need three things before you can trust more than one agent at a time, and the last
commits on this branch build them:

- **A self-verification loop you trust.** `BookmarkApiIntegrationTest` runs every
  endpoint against a real Postgres via Testcontainers. `tagSearchMatchesWholeTagsOnly`
  is the test that would have caught the bug above. `./mvnw verify` green now means the
  API works.
- **A definition of done agents follow.** `CLAUDE.md`: verify passes, and never weaken
  a test to get there. Step 2 adds an independent review gate on top.
- **CI as the floor.** The same verify runs on every pull request and every push to
  main, for humans and agents alike.

Then: run more than one agent, auto mode on, and let the gates do the first pass.

```bash
git switch step-02-parallel
```

## Run it

```bash
./mvnw spring-boot:run
./mvnw verify   # Docker required from this branch on (Testcontainers)
```
