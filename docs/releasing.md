# Releasing Picmorrow

A release is one click to prepare and one approval to ship. Nothing is tagged or sent to Play
until you approve it.

## Each release

1. **Actions > Cut Release > Run workflow** on `main`, with the version (for example `1.1.0`) and
   the Play track to ship to after approval (`alpha`, the closed testing track, by default).
2. The **prepare** job:
   - makes `release/1.1` from `main` (a patch like `1.1.1` reuses `release/1.1`),
   - sets `MARKETING_VERSION` in `iosApp/Configuration/Config.xcconfig`,
   - drafts the Play "What's new" text in `fastlane/metadata/android/en-US/changelogs/default.txt`
     from the PRs merged since the last `v*` tag,
   - opens the release PR into `main` with the full list of PRs and the `regression` label,
   - starts the **Regression** workflow on the branch. Its report is linked on the PR.
3. Read the release PR. Edit the Play notes on the branch if you want (they must stay under 500
   characters). A push to the branch runs Regression again.
4. When the report is green, open the Cut Release run and **approve the ship job**
   ("Review deployments" > `release` > Approve). It checks that Regression passed on the branch's
   latest commit, tags that commit `v1.1.0` and starts **Play Release** for the tag. If Regression
   had not passed yet, the job fails without tagging; re-run it once Regression is green.
5. After Play Release finishes, promote the build to production in Play Console when you are happy,
   and merge the release PR into `main` so `main` has the version and notes.

Fixes for a release go on `release/1.1` (a PR into that branch, or cherry-picks), then cut the
patch version (`1.1.1`) the same way.

## One-time setup

1. **Settings > Environments > New environment** named `release`:
   - **Required reviewers:** add yourself. Leave "Prevent self-review" off, since you are the only
     reviewer.
   - **Deployment branches and tags:** Selected branches, add `main` (the workflow runs from main).
2. **Settings > Actions > General > Workflow permissions:** tick "Allow GitHub Actions to create and
   approve pull requests", so the workflow can open the release PR.
3. The regression setup in `regression/README.md` (Pages source, `regression` label).
4. Play Release already needs its secrets (`RELEASE_KEYSTORE_*`, `FIREBASE_CONFIG_RELEASE`,
   `PLAY_SERVICE_ACCOUNT_JSON`).

## Good to know

- The release PR is opened by GitHub Actions, so the usual PR checks (PR rules, quality checks) do
  not start on it by themselves; push a commit to the branch, or close and reopen the PR, to run
  them if `main` requires them before merging. The Regression run covers the unit tests, the Maestro
  journeys and the Appium suite.
- The tag is made by the workflow's own token, which does not start workflows on its own, so the
  ship job starts Play Release for the tag directly. Pushing a `v*` tag yourself still works as
  before.
- If a tag protection rule or ruleset covers `v*` tags, allow GitHub Actions to create them.
