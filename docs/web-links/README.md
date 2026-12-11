# Web links (App Links and Universal Links)

Links under `https://shyakdas.github.io/Picmorrow-Photo-Tasks/open/` open Picmorrow when it is
installed (routes in `shared/.../navigation/WebLinks.kt`) and the page in `docs/open/` when it is not.

Android and iOS only trust these links once the **host root** serves two files. GitHub Pages
publishes this repo under `/Picmorrow-Photo-Tasks/`, so the files here are templates; they have to be
served from `https://shyakdas.github.io/.well-known/`, which is the `shyakdas.github.io` repository
(or move everything to a custom domain).

1. Create the repository `shyakdas/shyakdas.github.io` (public, Pages on the default branch) with a
   `.nojekyll` file at the root, so `.well-known/` is published.
2. Copy `assetlinks.json` to `.well-known/assetlinks.json` there. Replace the fingerprints with the
   SHA-256 of the Play app signing key (Play Console > Test and release > App integrity > App signing)
   and of your debug keystore (`keytool -list -v -keystore ~/.android/debug.keystore`, password `android`).
3. Copy `apple-app-site-association` to `.well-known/apple-app-site-association` (no extension,
   served as `application/json`) and replace `REPLACE_WITH_TEAM_ID` with your Apple team id.
4. In the Apple developer portal the App ID needs the Associated Domains capability. With automatic
   signing Xcode adds it on the next device build, because the app's entitlements already list
   `applinks:shyakdas.github.io`.
5. Check: `adb shell pm verify-app-links --re-verify com.picmorrow` then
   `adb shell pm get-app-links com.picmorrow` should show `verified`.

To use another domain, change `WebLinks.Host` / `PathPrefix`, the intent filter in
`androidApp/src/main/AndroidManifest.xml`, `iosApp/Configuration/iosApp.entitlements` and the paths in
these templates.
