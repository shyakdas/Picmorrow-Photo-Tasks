# Releasing Picmorrow

## Deploy to Google Play (the way to ship)

Press **Cut release**, **Deploy to closed testing** or **Deploy to production** on
[shyakdas.github.io/releases](https://shyakdas.github.io/releases/), or go to Actions >
**Deploy to Google Play** > Run workflow on `main` and pick the track. The dashboard shows the
current release's progress: branch cut, Regression, closed testing, release PR merged, production.

- **release-cut** (the default) does the first half of closed-testing below: it cuts `release/X.Y`,
  sets the version, drafts the notes, opens the release PR and runs **Regression**, then stops.
  Nothing is built, uploaded or tagged. Push any fixes to the branch, then run **closed-testing**
  with the same version (or blank) to ship it; it reuses the branch and skips Regression if it
  already passed on the same commit. Deploy refuses a version whose tag already exists.

- **closed-testing** cuts `release/X.Y` from `main` (blank version = next minor after the latest
  `v*` tag, so 1.2.0 next; type `1.1.1` to patch `release/1.1`), sets `MARKETING_VERSION`, drafts the
  Play notes, opens the release PR, runs **Regression** on the branch and waits for the report. Only
  if it passes does it build the signed bundle with the next free versionCode on Play, check it,
  upload it to closed testing (`alpha`), tag `vX.Y.Z` and write a GitHub Release.
- **production** waits for your approval in the `production` environment, then promotes the build
  that is in closed testing now to production, without rebuilding.

Failures fail the run with a titled error, GitHub emails whoever pressed Run and the dashboard shows
the failed run. The steps live in the shared workflow in
[shyakdas.github.io](https://github.com/shyakdas/shyakdas.github.io/blob/main/.github/workflows/android-release.yml),
with the list of people allowed to deploy (`.github/deployers.txt`).

Play Release (`play-release.yml`, on a `v*` tag or a manual run) still works as before. Use one
flow per version: Deploy picks the versionCode from what is on Play, while Play Release uses
100 + its run number, so after a Deploy the old flow's versionCode can be too low for Play.

One-time setup for Deploy: the `production` environment with yourself as required reviewer (`main`
only), the existing secrets (`RELEASE_KEYSTORE_*`, `FIREBASE_CONFIG_RELEASE`,
`PLAY_SERVICE_ACCOUNT_JSON`), the `play-app` topic on the repo, and Settings > Actions > General >
Workflow permissions > "Allow GitHub Actions to create and approve pull requests" so Deploy can
open the release PR.

## Good to know

- The release PR is opened by GitHub Actions, so the usual PR checks (PR rules, quality checks) do
  not start on it by themselves; push a commit to the branch, or close and reopen the PR, to run
  them if `main` requires them before merging. The Regression run covers the unit tests, the Maestro
  journeys and the Appium suite.
- If a tag protection rule or ruleset covers `v*` tags, allow GitHub Actions to create them.
