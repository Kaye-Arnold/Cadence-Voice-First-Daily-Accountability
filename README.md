# Cadence

Cadence is an offline-first Android accountability app and a Next.js release site. The Android core uses Room, local alarms, and optional on-device speech; it does not request internet access or require an account. Source baseline: the `cadence-monorepo` revision supplied in `Kaye-Arnold/Agentic-Bucket` (commit `7f1ac98`).

## Build and validation status

A successful build or a high-priority notification is not a delivery guarantee. Android/HiOS can suppress notifications or delay alarms, especially in battery saver, after force-stop or while the phone is off. Follow [the device validation protocol](docs/DEVICE_VALIDATION.md) on the actual TECNO POP 7 / BF6. The <90 MB PSS and <1.2 s cold-start targets are **not proven** by source code. Do not rely on this app for critical reminders until tested.

## Android

Open `android/` in Android Studio with JDK 17 and SDK 35. From the command line:

```sh
cd android
./gradlew testDebugUnitTest lintDebug assembleDebug
# Requires a connected device/emulator:
./gradlew connectedDebugAndroidTest
```

Choose a future date and time for a task. Start it, add a typed or on-device voice report, and mark it done. In Wrap up, save a typed or spoken daily reflection. Data is local and Android backup is disabled. Speech depends on a device-provided offline model; typing remains available. The app does not implement account recovery or cloud backup.

### Database and upgrade

The application ID is `dev.cadence.app`. A Room 1→2 migration preserves existing tasks from **the revised `dev.cadence.app` v1**, adds nullable reports and delivery tracking, and creates a `daily_reflections` table keyed by local date. As v1 did not track delivery, already-past reminders are marked delivered during migration rather than replayed. SQLite triggers enforce initial and allowed status transitions on every database open; the compare-and-set DAO guards stale UI operations. The state graph includes recovery edges from `SNOOZED` and `RESCHEDULED` to `IN_PROGRESS` or `SKIPPED` so those states remain actionable. Completed/skipped items may be reopened tomorrow.

The older `com.cadence.accountability` app from this repository's prior implementation is a **different Android application ID**. This APK installs alongside it and cannot read its private database or update it in place. No automatic cross-app data migration is provided. Even with the same ID, in-place upgrades require the same signing certificate and a non-decreasing version code.

### Reminder behavior

The alarm receiver validates and atomically claims the current scheduled instant in Room and attempts a high-priority, tappable notification before optional TTS. Duplicate or stale alarms cannot claim the same scheduled instant. After either notification outcome, TTS is independently attempted when user and audio policies permit it. TTS initialization has a 2.5-second limit and is not the delivery mechanism. Notifications may be denied or disabled; audio is suppressed without the optional DND policy access, in silent/DND mode, or when a local voice is unavailable. The system may reclaim the process between the database operation and notification delivery; these mechanisms do **not** guarantee exactly-once delivery.

On boot, time or timezone change, package update, or exact-alarm grant, eligible alarms are reconciled. Undelivered reminders up to 15 minutes overdue are scheduled immediately; older ones remain visible in the task list as missed and are not automatically replayed. A normal inexact alarm can be delayed longer by the OS. A timezone change preserves the original absolute instant; the displayed local time may change. Exact permission is checked before scheduling; without it, the inexact idle-compatible fallback may be late. Today’s list is refreshed at local midnight and on time/date/timezone broadcasts.

On TECNO/HiOS, enable notifications and Alarms & reminders; exempt Cadence from battery optimization and review auto-start, Phone Master and DuraSpeed controls. Labels vary by firmware. Test with the screen locked and after reboot. Force-stop and OEM restrictions can still prevent delivery.

## Release signing

CI runs Android unit tests and lint, Python release-verification tests, and web lint/build/typecheck and release-metadata tests on PRs and main. Tagged publishing waits for both build jobs to pass. Non-tag runs build a debug APK only. A tag matching `vMAJOR.MINOR.PATCH` builds a release **only if all** `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD` secrets are present and valid; missing or invalid signing fails the tag job. The workflow publishes `cadence-android-latest.apk` and `cadence-android-latest.apk.sha256` to GitHub Releases. Keep and back up the same private signing key for every update; do not commit it. Local `assembleRelease` without signing inputs fails instead of falling back to a debug key. Follow [the release verification checklist](docs/RELEASE_VERIFICATION.md); neither a passing unit test nor a checksum alone verifies an actual signed upgrade or website download.

Public tag version code is `major * 1_000_000 + minor * 1_000 + patch` (major ≤ 2099, minor/patch ≤ 999). CI rejects a tag that is not strictly newer than other semantic tags in the checkout. The local default is version code `1000000` / `1.0.0`. Coordinate release tagging to avoid simultaneous release races and confirm the version code exceeds any previously distributed `dev.cadence.app` version. Debug artifacts are not public releases and are not interchangeable with production signing.

Verify a downloaded APK against the release's checksum:

```sh
sha256sum cadence-android-latest.apk
# Compare the output with cadence-android-latest.apk.sha256 on the GitHub release.
```

A checksum detects corruption but does not authenticate a maliciously replaced APK and checksum. Verify the signing certificate independently with Android build-tools `apksigner verify --print-certs` against a trusted published fingerprint before installing. The site displays GitHub's asset digest when available, or tries the published checksum file; it does not itself verify the downloaded bytes.

## Website

```sh
cd web
npm ci
npm run lint
npm run build
npm run typecheck
npm run test:release
npm run dev
```

On Vercel, set the root directory to `web`. Fonts are bundled locally with their OFL licenses. The hero queries GitHub's latest release for the exact named APK, displays its version, size and checksum when available, and provides retry and a releases-page fallback. The web page and release API need network access; the Android core does not. GitHub rate limits, missing assets and browser CORS can prevent loading release metadata or the checksum.

### Reminder outcome and completion integrity (schema v3)

A reminder transitions from `PENDING` to `CLAIMED`, then either `SUBMITTED` (Android accepted `notify()`) or `UNAVAILABLE` (permission, app/channel settings, or a notification error). Submission does **not** prove that the user saw or heard the notification. Interrupted claims become `RECOVERY` after a two-minute lease when the app is open or recovery runs; pending reminders outside the 15-minute reboot or app-start grace window are `MISSED`. These states appear on the task card with an explicit retry action. v2 claimed reminders migrate to `LEGACY_UNKNOWN`, because the former marker could not establish whether a notification was posted. No automatic replay is attempted for these ambiguous records.

The Done action writes the completion status, latest report, and report-history record in one Room transaction; a stale or invalid state changes neither. Report text in the editor is a draft until Done, and may be empty. Each completion appends an immutable report record, so reopening and completing again does not overwrite earlier reports. The task card shows the latest report; report history retains earlier completions. A crash after Android accepts a notification but before its database outcome commits may result in a retry; the notification uses a stable task ID so it replaces the same notification. Device policy, channel settings, DND, force-stop, and process death can still prevent or delay an alert.

### Task visibility and creation drafts (schema v4)

The task browser separates active tasks scheduled after the current time (Upcoming) from active tasks at or before it (Overdue). It refreshes while open; dates are shown in the current device time zone. History includes completed and skipped tasks as well as reopened tasks with saved reports. Report history shows every stored completion, newest first. Legacy reports copied during the v2→v3 migration may show the task's creation time instead of the unknown completion time; older completed tasks may have no report.

The creation editor keeps one local draft in Room. Edits are queued for local persistence; wait for a save to finish before closing the app, since a sudden process kill or storage failure can interrupt a pending edit. Task insertion and clearing that exact draft happen in one transaction. A failed validation or database save leaves the draft in the editor; a failed draft write is reported rather than claimed as durable. If a task is saved but alarm scheduling fails, the editor is cleared to avoid duplicating the task, and a warning is shown. No cloud backup is provided.

### Task deletion and alarm cleanup

**Delete task** on a task card asks for confirmation, then permanently removes the task and its saved report history in one Room transaction. Cadence then asks Android to cancel the alarm and clear the notification. A stale alarm cannot claim a deleted task, but a prompt already seen or speech already started cannot be undone. Daily reflections are kept.
