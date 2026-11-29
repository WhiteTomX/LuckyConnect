---
paths:
  - ".github/workflows/**"
  - ".github/actions/**"
---

# GitHub Actions workflows

- Use the latest release of each action and pin it to the full commit SHA, with the version as a comment: `uses: actions/checkout@<sha> # v7.0.1`. Dependabot (`.github/dependabot.yml`) keeps the pins current.
- Default to `permissions: contents: read` at the top level; grant more per job only where needed.
- Set `persist-credentials: false` on `actions/checkout` unless a later step needs to push.
- Give every job a `timeout-minutes`.
- Pass `${{ }}` values to `run:` scripts through `env:`, not inline, to avoid script injection.
