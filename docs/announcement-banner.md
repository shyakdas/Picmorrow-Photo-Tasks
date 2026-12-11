# Announcement banner

A banner at the bottom of the app for outages or news, set in Firebase Remote Config with no app
release. It shows on every screen once the app has started (not over the required-update screen),
above the "new version" banner when both are up.

| Parameter | Value |
| --- | --- |
| `announcement_id` | Any short id, for example `outage-2027-01-05`. Required. |
| `announcement_message` | The text people read. Required. |
| `announcement_level` | `info` (default, dark card) or `warning` (error colors, for outages). |
| `announcement_link_url` | Optional `https://` link for a button. Anything else is ignored. |
| `announcement_link_label` | Optional button text; "Learn more" when empty. |

The close button hides that `announcement_id` for good on that device, so give every new announcement
a new id. To take a banner down, clear `announcement_message` (or `announcement_id`) and publish.

The app reads the values already on the device at start, then fetches fresh ones (every launch in
debug builds, at most twice a day in release builds), so a change can take up to 12 hours to reach
everyone. For an outage, publish it as soon as you know.

Analytics: `announcement_shown`, `announcement_link_opened` and `announcement_dismissed`, each with the
`announcement_id` (see `docs/analytics-events.md`).
