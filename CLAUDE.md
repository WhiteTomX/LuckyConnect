# CLAUDE.md

## Pull requests

After creating or pushing to a PR, check its GitHub Actions run and fix what it reports before calling the work done:

1. Wait for the checks to finish: `gh pr checks <pr> --watch`
2. On failure, read the failing log: `gh run view <run-id> --log-failed`
3. Check **warnings as well as errors** — they appear as annotations, not as failed checks:
   `gh api repos/{owner}/{repo}/check-runs/<job-id>/annotations --jq '.[] | "\(.annotation_level): \(.message)"'`
   (job IDs: `gh run view <run-id> --json jobs --jq '.jobs[] | "\(.databaseId) \(.name)"'`)
4. Fix errors and warnings (e.g. deprecated action versions, Node.js runtime deprecations), push, and repeat until the run is clean. If a warning can't be fixed, say so in the PR.

## GitHub Actions

- Pin every action to a full commit SHA with the version as a comment: `uses: actions/checkout@<sha> # v7.0.1`. Dependabot (`.github/dependabot.yml`) keeps them current.
- Default to `permissions: contents: read`; grant more per job only where needed.
- Pass `${{ }}` values to `run:` scripts through `env:`, not inline.
