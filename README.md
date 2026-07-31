# read-later — Step 0: Gated

> Companion repo for the **Steps of AI Adoption** video — [watch the video](VIDEO_LINK_PLACEHOLDER).
> Next: `step-01-assisted`

## Where you are

The whole AI toolbox at this step is a chat window in a browser. No agent in the repo,
no AI in the IDE. When you want help with a feature, you ask claude.ai, copy the code it
gives you, and paste it in yourself. Outputs only exist where you put them.

The app: one entity, a REST API, a service layer, two thin slice tests. Working, lightly
tested, no guardrails.

Try it: ask claude.ai to add an endpoint that returns the count of unread bookmarks to
this app, and paste its code in by hand. Then throw it away with `git restore .` and
notice what you just did.

## The bottleneck

You are the transport layer. Every line flows through your clipboard and your judgment.
The AI can write code, but it can't see your codebase, run your tests, or check its own
work. What usually holds people here isn't skill, it's process: approval gates, a
cost-per-token mindset, no path for AI to touch the repo directly.

## Moving to Step 1

Put an agent where the code lives. Claude Code in the IDE, the CLI, or the desktop app
can read this repo, make the change in place, and show you the diff.

```bash
git switch step-01-assisted
```

## Run it

Requires Java 25+ and Docker (Postgres starts via Docker Compose).

```bash
./mvnw spring-boot:run
./mvnw verify
```

Verify is green. But look at what the tests actually check before you trust that green.

You are not behind. This is a real step on the map, and it is where the climb starts.
