# Picmorrow Play Store Privacy Checklist

This checklist reflects the app behavior audited on 30 September 2026. Re-audit it whenever dependencies, permissions, analytics, ads, accounts, networking, or storage behavior change.

## Before submission

- Deploy `docs/privacy-policy.html` to a public, non-editable, non-geofenced HTML URL.
- The app currently expects: `https://shyakdas.github.io/Picmorrow-Photo-Tasks/privacy-policy.html`.
- In GitHub, open **Settings > Pages**, choose **Deploy from a branch**, then select `main` and `/docs`.
- Verify that URL works without login, JavaScript, redirects, or a file download.
- Use the same URL in Play Console under **Policy and programs > App content > Privacy policy**.
- Keep the developer identity/contact in the policy consistent with the Play Store listing.
- Confirm the in-app Privacy Policy link opens the same governing policy.

## Data safety answers

Based on the current code and dependencies:

- **Does the app collect or share required user data types?** No. Google defines collection as transmitting data off the device; Picmorrow has no Internet permission, backend, analytics, ads, or tracking SDK.
- **Data shared with third parties?** No.
- **Account creation?** No.
- **Account deletion URL required?** No, because Picmorrow does not provide an app account. Complete the Data deletion questions accurately in Play Console.
- **User deletion control?** Yes. Tasks and app-held photos can be deleted in the app; uninstalling removes remaining app-held data. Gallery exports must be deleted from the gallery separately.
- **Data encrypted in transit?** Not applicable because the app does not transmit user data.

Recheck every transitive SDK before answering. Adding crash reporting, analytics, ads, cloud sync, support chat, or network image loading changes these answers.

## App content declarations

- Ads: **No** with the current build.
- App access/sign-in: no credentials required.
- Target audience: choose the actual intended age groups. If children are included, review the Families policy before release.
- Complete the content-rating questionnaire.
- Declare camera and notification usage consistently with the store description and privacy policy.
- Camera and notifications are runtime permissions, but they are not the broad storage, SMS, call-log, or background-location permissions that normally trigger specialized declaration forms.

## Policy maintenance

- Update both the in-app policy and hosted policy before releasing changed data practices.
- Update the effective date when policy content changes.
- Keep the support pathway active.
- Test policy and support links from a release build.
- Keep Android cloud backup disabled while claiming app-held data is local-only.

## Official references

- [Google Play User Data policy](https://support.google.com/googleplay/android-developer/answer/10144311)
- [Prepare your app for review](https://support.google.com/googleplay/android-developer/answer/9859455)
- [Provide information for the Data safety section](https://support.google.com/googleplay/android-developer/answer/10787469)
- [Account deletion requirements](https://support.google.com/googleplay/android-developer/answer/13327111)
- [Android permission best practices](https://developer.android.com/training/permissions/usage-notes)

## Automated Play uploads (`.github/workflows/play-release.yml`)

One-time setup:

1. Pay the one-time developer fee, verify your identity, create the app in Play Console.
2. Upload the first signed AAB by hand (artifact of the latest **Build - Release AAB** run on main) to the
   **Closed testing** track and accept Play App Signing. Play API uploads only work after this.
3. In Google Cloud (any project), enable the **Google Play Android Developer API**, create a service account
   and download a JSON key.
4. In Play Console > **Users and permissions**, invite the service account email with "Release to testing
   tracks" (and "Release to production" when you are ready), for Picmorrow.
5. Add the JSON key as the GitHub Actions secret `PLAY_SERVICE_ACCOUNT_JSON`.

Releasing:

- Push a tag such as `v1.0.1`: the workflow builds the signed AAB (versionName `1.0.1`, versionCode
  100 + run number) and sends it to the closed testing track (`alpha`).
- Or run **Actions > Play Release** and pick `internal`, `alpha` or `production`, and `completed` or `draft`.
- Release notes come from `fastlane/metadata/android/en-US/changelogs/default.txt` (500 characters max).
- The R8 mapping file is uploaded with the bundle so Play vitals shows readable stack traces.
