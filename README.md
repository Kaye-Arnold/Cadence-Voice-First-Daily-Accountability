<a id="readme-top"></a>

<div align="center">

<img src="./docs/assets/banner.png" alt="Cadence: daily accountability, without the noise. Voice-first, offline-first Android app." width="100%" />

<br /><br />

<a href="https://github.com/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability/actions/workflows/release-apk.yml"><img src="https://github.com/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability/actions/workflows/release-apk.yml/badge.svg" alt="Android CI and APK release status" /></a>
<a href="https://github.com/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability/releases/latest"><img src="https://img.shields.io/github/v/release/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability?color=465D91" alt="Latest GitHub Release" /></a>

<br />

<img src="https://img.shields.io/badge/Android-12%2B-2E6B4F?style=for-the-badge&logo=android&logoColor=white" alt="Android 12+" />
<img src="https://img.shields.io/badge/Kotlin-2.0-465D91?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin 2.0" />
<img src="https://img.shields.io/badge/Jetpack_Compose-Material%203-586071?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose Material 3" />
<img src="https://img.shields.io/badge/Next.js-15-10131B?style=for-the-badge&logo=nextdotjs&logoColor=white" alt="Next.js 15" />
<a href="./LICENSE"><img src="https://img.shields.io/badge/License-MIT-705A78?style=for-the-badge" alt="License MIT" /></a>

<h3>A calm daily planner you can talk to, that works without the internet.</h3>

<p>
  <a href="https://github.com/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability/releases/latest/download/cadence-android-latest.apk"><img src="https://img.shields.io/github/v/release/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability?style=for-the-badge&logo=android&logoColor=white&label=Download%20latest%20APK" alt="Download latest Cadence APK" /></a>
  &nbsp;
  <a href="https://cadence-voice-assistant.vercel.app"><img src="https://img.shields.io/badge/Download_Portal-cadence--voice--assistant.vercel.app-10131B?style=for-the-badge&logo=vercel&logoColor=white" alt="Open Cadence Download Portal" /></a>
</p>

<p>
  <a href="#get-cadence"><strong>Download</strong></a> &nbsp;·&nbsp;
  <a href="#product-preview">Product preview</a> &nbsp;·&nbsp;
  <a href="#the-daily-loop">How it works</a> &nbsp;·&nbsp;
  <a href="#mobile-ui-preview">Screens</a> &nbsp;·&nbsp;
  <a href="#project-status">Status</a> &nbsp;·&nbsp;
  <a href="#for-developers">For developers</a>
</p>

</div>

## Get Cadence

Install the signed **Android 12+** APK directly from [GitHub Releases](https://github.com/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability/releases/latest) or via the [download portal](https://cadence-voice-assistant.vercel.app) (which includes step-by-step Android/HiOS setup guidance):

1. **Download:** [`cadence-android-latest.apk`](https://github.com/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability/releases/latest/download/cadence-android-latest.apk) (latest stable release) · [SHA-256 checksum](https://github.com/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability/releases/latest/download/cadence-android-latest.apk.sha256)
2. **Install:** Open the APK on your Android 12+ phone and allow installs from your browser or file manager if prompted.
3. **Allow reminders:** In Cadence → **Setup**, grant Notifications and Alarms & reminders access (and exempt Cadence from battery restrictions on OEM skins like TECNO HiOS).

> [!NOTE]
> The latest stable APK is published for early testing and review, while final on-device hardware validation and release sign-off remain incomplete — see [Project Status](#project-status) before relying on Cadence for critical reminders.

## Product Preview

<div align="center">
<img src="./docs/assets/app-tour.gif" alt="Animated interface design tour of the Today, Plan, Reflect and Setup HTML prototypes" width="760" />
<br />
<sub>Interface design tour rendered from Cadence's HTML prototypes (not live Android device captures).</sub>
</div>

## Why Cadence

Most habit apps punish a missed day. Cadence is built on one idea: **consistency is built by returning, not by never falling behind.**

<table>
<tr>
<td align="center" width="25%" valign="top"><img src="./docs/assets/icons/wifi-off.svg" width="40" height="40" alt="" /><br /><br /><strong>Offline-first</strong><br /><sub>Tasks and reminders stay on your phone; no account or cloud backend is required.</sub></td>
<td align="center" width="25%" valign="top"><img src="./docs/assets/icons/mic.svg" width="40" height="40" alt="" /><br /><br /><strong>Voice-first task drafts</strong><br /><sub>Say a task and time; on-device dictation fills a reviewable draft. Typing always works.</sub></td>
<td align="center" width="25%" valign="top"><img src="./docs/assets/icons/bell-ring.svg" width="40" height="40" alt="" /><br /><br /><strong>Gentle reminders</strong><br /><sub>Prompts at the time you choose, with honest status if one may have been missed.</sub></td>
<td align="center" width="25%" valign="top"><img src="./docs/assets/icons/heart-handshake.svg" width="40" height="40" alt="" /><br /><br /><strong>No streak shame</strong><br /><sub>Missed a day? Come back. Snooze, reschedule or skip without penalty.</sub></td>
</tr>
</table>

## The Daily Loop

<div align="center">
<img src="./docs/assets/daily-loop.gif" alt="Plan, Prompt, Act, Report, Reflect" width="100%" />
</div>

<p align="right"><a href="#readme-top">Back to top</a></p>

## Mobile UI Preview

Screen designs for all five core screens, rendered from the HTML prototypes (not captures from a device). To inspect them interactively in a local browser, open [`docs/preview-wrapper.html`](./docs/preview-wrapper.html).

### Light Mode — Core Screens

<div align="center">
  <table>
    <tr>
      <td align="center" width="33%">
        <img src="./docs/screenshots/cadence-splash-light.png" alt="Cadence Splash Startup screen (Light)" width="240" />
        <br />
        <strong>01 · Splash — Startup</strong>
        <br />
        <sub>Voice Companion wordmark &amp; sound-bar launch state</sub>
      </td>
      <td align="center" width="33%">
        <img src="./docs/screenshots/cadence-today-light.png" alt="Cadence Today Next Move screen (Light)" width="240" />
        <br />
        <strong>02 · Today — Next Move</strong>
        <br />
        <sub>Active task hero, quick check-in &amp; push-to-talk entry</sub>
      </td>
      <td align="center" width="33%">
        <img src="./docs/screenshots/cadence-loop-light.png" alt="Cadence Daily Loop and Plan screen (Light)" width="240" />
        <br />
        <strong>03 · Daily Loop &amp; Plan</strong>
        <br />
        <sub>Five-part rhythm &amp; local task scheduling draft</sub>
      </td>
    </tr>
  </table>
  <table>
    <tr>
      <td align="center" width="50%">
        <img src="./docs/screenshots/cadence-reflect-light.png" alt="Cadence Reflect and History screen (Light)" width="240" />
        <br />
        <strong>04 · Reflect &amp; History</strong>
        <br />
        <sub>Calm review, recent check-ins &amp; on-device privacy summary</sub>
      </td>
      <td align="center" width="50%">
        <img src="./docs/screenshots/cadence-setup-light.png" alt="Cadence Reminder and Device Setup screen (Light)" width="240" />
        <br />
        <strong>05 · Reminder &amp; Device Setup</strong>
        <br />
        <sub>Notifications, exact alarms, voice input &amp; DND guidance</sub>
      </td>
    </tr>
  </table>
</div>

<details>
<summary><strong>Dark Mode — Core Screens (5 Screens)</strong></summary>
<br />
<div align="center">
  <table>
    <tr>
      <td align="center" width="33%">
        <img src="./docs/screenshots/cadence-splash-dark.png" alt="Cadence Splash Startup screen (Dark)" width="240" />
        <br />
        <strong>01 · Splash — Startup (Dark)</strong>
      </td>
      <td align="center" width="33%">
        <img src="./docs/screenshots/cadence-today-dark.png" alt="Cadence Today Next Move screen (Dark)" width="240" />
        <br />
        <strong>02 · Today — Next Move (Dark)</strong>
      </td>
      <td align="center" width="33%">
        <img src="./docs/screenshots/cadence-loop-dark.png" alt="Cadence Daily Loop and Plan screen (Dark)" width="240" />
        <br />
        <strong>03 · Daily Loop &amp; Plan (Dark)</strong>
      </td>
    </tr>
  </table>
  <table>
    <tr>
      <td align="center" width="50%">
        <img src="./docs/screenshots/cadence-reflect-dark.png" alt="Cadence Reflect and History screen (Dark)" width="240" />
        <br />
        <strong>04 · Reflect &amp; History (Dark)</strong>
      </td>
      <td align="center" width="50%">
        <img src="./docs/screenshots/cadence-setup-dark.png" alt="Cadence Reminder and Device Setup screen (Dark)" width="240" />
        <br />
        <strong>05 · Reminder &amp; Device Setup (Dark)</strong>
      </td>
    </tr>
  </table>
</div>
</details>

<details>
<summary><strong>Brand Mnemonic (Autoplaying 16:9 Loop)</strong></summary>
<br />
<div align="center">
  <a href="https://res.cloudinary.com/bjjgeohk/video/upload/v1797394517/cadence_brand_mnemonic_djwol7.mp4">
    <img src="https://res.cloudinary.com/bjjgeohk/video/upload/w_640,h_360,c_fill,q_auto:eco,fl_animated,fl_awebp,e_loop/v1797394517/cadence_brand_mnemonic_djwol7.webp" alt="Cadence Brand Mnemonic (autoplaying 16:9 loop)" width="480" />
  </a>
  <p>
    <sub>
      Autoplaying silent loop (640×360 animated WebP) · <a href="https://res.cloudinary.com/bjjgeohk/video/upload/v1797394517/cadence_brand_mnemonic_djwol7.mp4">Watch full MP4 with sound ↗</a>
    </sub>
  </p>
</div>
</details>

<p align="right"><a href="#readme-top">Back to top</a></p>

## Project Status

A signed latest stable APK and SHA-256 checksum are published on [GitHub Releases](https://github.com/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability/releases/latest) and linked from the live [download portal](https://cadence-voice-assistant.vercel.app), while final on-device hardware testing and release sign-off remain incomplete:

| | Area | Status |
|:---:|---|---|
| <img src="./docs/assets/icons/circle-check.svg" width="22" height="22" alt="" /> | Offline Android app: tasks, reports, reflections, drafts | Built |
| <img src="./docs/assets/icons/circle-check.svg" width="22" height="22" alt="" /> | Reminder tracking and recovery after reboot or time changes | Built |
| <img src="./docs/assets/icons/circle-check.svg" width="22" height="22" alt="" /> | Signed latest stable APK + `.sha256` sidecar on GitHub Releases & live download portal | Published |
| <img src="./docs/assets/icons/circle-check.svg" width="22" height="22" alt="" /> | Interface design previews, light and dark | Built |
| <img src="./docs/assets/icons/clock.svg" width="22" height="22" alt="" /> | On-device hardware regression suite (API 31+ / TECNO POP 7 BF6) | Pending |
| <img src="./docs/assets/icons/clock.svg" width="22" height="22" alt="" /> | End-to-end signed upgrade & distribution sign-off ([M4 checklist](./docs/RELEASE_VERIFICATION.md)) | Pending |
| <img src="./docs/assets/icons/clock.svg" width="22" height="22" alt="" /> | Seven-day offline hardware dogfooding gate ([M5 protocol](./docs/DEVICE_VALIDATION.md)) | Not run |

> [!IMPORTANT]
> A passing CI build or a high-priority notification is **not** a delivery guarantee. Android and phone makers (such as TECNO HiOS) can delay or suppress reminders. Follow the [device validation protocol](./docs/DEVICE_VALIDATION.md) before relying on Cadence for critical reminders. The `<90 MB` memory and `<1.2 s` cold-start figures are **unverified targets**, not measurements.

<p align="right"><a href="#readme-top">Back to top</a></p>

## For Developers

[Architecture](./docs/DESIGN_AND_ARCHITECTURE.md) · [Device validation](./docs/DEVICE_VALIDATION.md) · [Release verification](./docs/RELEASE_VERIFICATION.md) · [Report a bug or request a feature](https://github.com/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability/issues)

<details>
<summary><strong>Engineering guarantees and their limits</strong></summary>
<br />

| Pillar | What Cadence Does | Honest Boundary |
|---|---|---|
| **Offline-First Core** | Stores tasks, reports, drafts, and reflections locally in Room (`cadence.db`). No accounts, cloud backend, or sync. | The optional startup mnemonic streams from a hosted asset; task, reminder, and reflection data remain local. `android:allowBackup="false"` means there is no account recovery or cloud backup. |
| **Voice-first task drafts** | Push-to-talk on-device recognition can fill a task title and common time phrase (for example, “read 10 pages tomorrow at 6 pm”); the user reviews and confirms before saving. Typing remains available. | Recognition depends on microphone permission and the device's offline language model. Date/time parsing is deliberately limited and deterministic; it is not a conversational assistant. Optional reminder TTS is separate and not the delivery mechanism. |
| **Local Reminders** | Schedules reminders via `AlarmManager` with boot, clock, timezone, package-update, and exact-alarm reconciliation. | Exact alarm permission is checked before scheduling; inexact fallback, DND, force-stop, and HiOS limits can delay or suppress alerts. |
| **State & History Integrity** | SQLite triggers + compare-and-set DAO enforce valid task transitions and append immutable completion reports in one transaction. | A crash between Android accepting `notify()` and Room committing the outcome may trigger an explicit retry. |
| **Verifiable Distribution** | Release workflow enforces monotonic semantic tags, fail-closed release signing, SHA-256 sidecars, and `verify_apk.py` signer checks. | A checksum detects corruption only; users must independently verify the signing certificate with `apksigner`. |

</details>

<details>
<summary><strong>Built with</strong></summary>
<br />

**Android application (`android/`)**

| Component | Technology / Version (Verified) |
|---|---|
| Language & Compiler | Kotlin `2.0.21`, JDK `17`, Gradle `8.9`, Android Gradle Plugin `8.7.3` |
| UI Framework | Jetpack Compose (`androidx.compose:compose-bom:2024.12.01`), Material 3 |
| Local Persistence | AndroidX Room `2.6.1` with KSP (`2.0.21-1.0.28`), SQLite triggers |
| Scheduling & Alerts | Android `AlarmManager`, `BroadcastReceiver` (`AlarmReceiver`, `AlarmBootReceiver`) |
| SDK Targets | `minSdk = 31` (Android 12), `targetSdk = 35`, `compileSdk = 35` |
| Typography | Locally bundled `Bebas Neue` & `DM Sans` (SIL OFL licenses in `android/app/src/main/assets/fonts/`) |

**Download website (`web/`) and release tooling (`scripts/`)**

| Component | Technology / Version (Verified) |
|---|---|
| Web Framework | Next.js `15.5.29` (App Router), React `19.1.1`, TypeScript `^5.9.2` |
| Web Verification | ESLint `^9.32.0`, `tsc --noEmit`, Node `22` (`node --test tests/release.test.mjs`) |
| Release Verification | Python `3.11+` (`scripts/release_version.py`, `scripts/verify_apk.py`, `unittest`) |
| CI / CD | GitHub Actions ([`.github/workflows/release-apk.yml`](./.github/workflows/release-apk.yml)) |

</details>

<details>
<summary><strong>Architecture, storage and reminder behaviour</strong></summary>
<br />

For the concise system overview, see [`docs/DESIGN_AND_ARCHITECTURE.md`](./docs/DESIGN_AND_ARCHITECTURE.md).

### Database Schema & Upgrades (`dev.cadence.app`)

- **Application IDs:** Release builds use `dev.cadence.app`; debug builds use `dev.cadence.app.debug`. The older `com.cadence.accountability` app from this repository's prior implementation is a **different Android application ID** — this APK installs alongside it, cannot read its private database, and does not perform automatic cross-app migration. Even with the same application ID, in-place upgrades require the same signing certificate and a non-decreasing `versionCode`.
- **Room Migrations (`v1 → v4`):**
  - **v1 → v2:** Preserves tasks from the revised `dev.cadence.app` v1, adds nullable `reportText` and `deliveredScheduledTime`, creates `daily_reflections` keyed by local date, and marks already-past v1 reminders delivered to prevent replay.
  - **v2 → v3:** Adds `reminderState` and `reminderClaimedAt`, creates immutable `task_reports` history, copies existing v2 reports (legacy rows may show creation time where completion time was unknown), and migrates v2 claimed reminders to `LEGACY_UNKNOWN` with no automatic replay.
  - **v3 → v4:** Creates single-row local `task_draft` persistence and adds an index on `task_reports (taskId, createdAt)`.
- **State Machine & SQLite Triggers:** Every database open installs SQLite triggers enforcing initial `PENDING` status, non-null completion reports, and valid status transitions (`PENDING`, `IN_PROGRESS`, `COMPLETED`, `SNOOZED`, `RESCHEDULED`, `SKIPPED`), including recovery edges from `SNOOZED` and `RESCHEDULED` to `IN_PROGRESS` or `SKIPPED`. Completed and skipped items may be reopened for tomorrow. The compare-and-set DAO rejects stale UI mutations.

### Reminder Lifecycle & Reconciliation

- **Delivery Outcomes:** Reminders move from `PENDING` → `CLAIMED` → `SUBMITTED` (Android accepted `notify()`) or `UNAVAILABLE` (denied permission, disabled channel, or notification error). Submission does **not** prove the user saw or heard the alert. Interrupted claims transition to `RECOVERY` after a 2-minute lease; pending reminders outside the 15-minute reboot/app-start grace window become `MISSED`. These states surface on the task card with an explicit retry action.
- **Audio & Notification Order:** The receiver atomically claims the scheduled instant in Room, attempts a high-priority tappable notification first, and then independently attempts optional TTS (2.5 s initialization cap) only when user settings, DND policy access, ringer mode, and an offline local voice permit it.
- **Reconciliation & Time Changes:** On `BOOT_COMPLETED`, `MY_PACKAGE_REPLACED`, `TIME_SET`, `TIME_CHANGED`, `TIMEZONE_CHANGED`, and `SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED`, eligible alarms are reconciled. Undelivered prompts up to 15 minutes overdue are scheduled immediately; older ones remain visible as missed without replay. Timezone changes preserve the absolute epoch instant (displayed local time may shift). Today's list refreshes at local midnight and on date/time/timezone broadcasts.
- **Task Browser, Drafts & Deletion:** Active tasks split into **Upcoming** (scheduled after now) and **Overdue** (at or before now). **History** retains completed, skipped, and reopened tasks with saved reports (newest first). The creation editor persists one local Room draft and inserts the task + clears that exact draft in one transaction (on failed alarm scheduling after task save, the editor clears to avoid duplicates and warns the user). Confirmed **Delete task** permanently deletes the task and its `task_reports` in one transaction, cancels the alarm, and clears its notification while keeping `daily_reflections`.

### TECNO / HiOS Device Guidance

On TECNO / HiOS devices (validation target: **TECNO POP 7 / BF6, Android 12, HiOS V11.0.0, 2 GB RAM**):

1. Enable **Notifications** and **Alarms & reminders** special access for Cadence.
2. Exempt Cadence from **Battery optimization** and review **Auto-start**, **Phone Master**, and **DuraSpeed** background controls (exact menu labels vary by firmware).
3. Test with the screen locked and after reboot using [`docs/DEVICE_VALIDATION.md`](./docs/DEVICE_VALIDATION.md). Force-stop and OEM restrictions can still prevent delivery.

<sub>Source baseline: the <code>cadence-monorepo</code> revision supplied in <code>Kaye-Arnold/Agentic-Bucket</code> (commit <code>7f1ac98</code>).</sub>

</details>

<details>
<summary><strong>Getting started</strong></summary>
<br />

### Prerequisites

- **Android app:** Android Studio (or Android command-line tools), **JDK 17**, **Android SDK 35** (`platforms;android-35`, `build-tools;35.0.0`).
- **Release website:** **Node.js 22** (matching CI) and `npm`.
- **Release verification scripts:** **Python 3.11+** (plus `apksigner` and `aapt` on `PATH` when inspecting signed APKs).

### Android App (`android/`)

Open `android/` in Android Studio with JDK 17 and SDK 35, or run from the command line:

```sh
cd android
./gradlew testDebugUnitTest lintDebug assembleDebug

# Requires a connected Android API 31+ device or emulator:
./gradlew connectedDebugAndroidTest
```

> Local `./gradlew assembleRelease` intentionally **fails closed** when release signing environment variables (`KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`) are absent, rather than falling back to a debug key.

### Release Website (`web/`)

```sh
cd web
npm ci
npm run lint
npm run test:release
npm run build
npm run typecheck
npm run dev
```

- **Deployment (Vercel):** Set the Vercel root directory to `web`.
- **Fonts & Metadata:** `Bebas Neue` and `DM Sans` are bundled locally under `web/app/fonts/` with their SIL OFL licenses. The hero queries GitHub's latest release API for `cadence-android-latest.apk`, displays its version, byte size, and SHA-256 digest (or checksum sidecar) when available, and provides retry + GitHub Releases fallback links. The website and optional startup mnemonic video use network access; Cadence’s task, reminder, and reflection core remains offline-capable.

### Release Scripts & Verification (`scripts/`)

Run the Python release-script unit tests from the repository root:

```sh
python3 -m unittest discover -s scripts/tests -v
```

Validate a proposed semantic release tag without creating a tag:

```sh
python3 scripts/release_version.py vMAJOR.MINOR.PATCH
```

</details>

<details>
<summary><strong>Usage and local UI preview</strong></summary>
<br />

### Daily Accountability Loop

1. **Plan:** Open **Today** or **Loop**, pick a future date and time, and save one meaningful task locally (typed or spoken via on-device recognition when available).
2. **Prompt:** Receive a local `AlarmManager` notification (plus optional on-device TTS when permitted).
3. **Act:** Start the task (`I'm ready`), defer it (`Snooze +10m`), reschedule, or skip without streak penalties.
4. **Report:** Add a typed or spoken completion report and mark the task **Done** (atomically commits status + immutable report history).
5. **Reflect:** Open **Reflect** (Wrap up) to save a private, per-local-day reflection and review recent check-ins.

### Local UI Preview Wrapper

To preview all 5 Cadence mobile screens side by side (Light, Dark, or paired Light + Dark) inside uniform phone frames with isolated styles and scripts:

1. Open [`docs/preview-wrapper.html`](./docs/preview-wrapper.html) directly in a browser (internet access is needed for Tailwind CSS CDN and Google Fonts referenced by the embedded HTML prototypes).
2. Switch between **Light (5)**, **Dark (5)**, and **Side-by-Side (10)** views, or click **Focus** on any screen for a 1:1 (`390 × 884`) capture stage.
3. Export node screenshots of `.phone-bezel` to `./docs/screenshots/cadence-<screen>-<theme>.png`.

</details>

<details>
<summary><strong>Release signing and APK verification</strong></summary>
<br />

CI ([`.github/workflows/release-apk.yml`](./.github/workflows/release-apk.yml)) runs Android unit tests & lint, Python release-validation tests, and web lint/tests/build/typecheck on pull requests and `main`.

- **Tagging & Version Codes:** Pushing a tag matching `vMAJOR.MINOR.PATCH` triggers release publishing **only after** both `android` and `web` jobs pass and **all** required secrets (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`) are valid. Version codes are derived as `major * 1_000_000 + minor * 1_000 + patch` (`major ≤ 2099`, `minor/patch ≤ 999`; local default `1001000` / `1.1.0`). CI rejects tags that are not strictly newer than existing semantic tags.
- **Published Assets:** `cadence-android-latest.apk` and `cadence-android-latest.apk.sha256` on GitHub Releases. Keep and back up the same private release keystore for every future update; never commit it.

Verify integrity and signer authenticity before installing a downloaded APK:

```sh
# 1. Verify file integrity against the release sidecar checksum
sha256sum cadence-android-latest.apk
# Compare output with cadence-android-latest.apk.sha256 from the GitHub Release.

# 2. Independently verify the APK signing certificate fingerprint
apksigner verify --print-certs cadence-android-latest.apk

# 3. Full local metadata, checksum, signer, and upgrade-compatibility check
python3 scripts/verify_apk.py \
  --apk /path/to/cadence-android-latest.apk \
  --checksum /path/to/cadence-android-latest.apk.sha256 \
  --expected-fingerprint "$TRUSTED_CERT_SHA256" \
  --expected-version-code "$PROPOSED_VERSION_CODE" \
  --previous-apk /path/to/previous-genuine-dev-cadence-app.apk
```

> **Trusted Signing Certificate SHA-256:** Not yet published separately; compare `apksigner verify --print-certs` against an independently trusted release fingerprint once [M4 release verification](./docs/RELEASE_VERIFICATION.md) is signed off.
> A checksum detects download corruption only; it does not authenticate a maliciously replaced APK + checksum pair. Follow [`docs/RELEASE_VERIFICATION.md`](./docs/RELEASE_VERIFICATION.md) before publishing or trusting a production upgrade.

</details>

## Contributing

Contributions that preserve Cadence's offline-first design and honest reliability boundaries are welcome:

1. Fork the repository and create a feature branch from `main`.
2. Keep task, reminder, and reflection flows offline-capable; avoid hosted backends and silent fallback signing. Network access is limited to optional assets such as the startup mnemonic video.
3. Run local checks before opening a Pull Request:
   - `python3 -m unittest discover -s scripts/tests -v`
   - `cd android && ./gradlew testDebugUnitTest lintDebug assembleDebug`
   - `cd web && npm ci && npm run lint && npm run test:release && npm run build && npm run typecheck`
4. Open a Pull Request describing the change and any on-device verification performed (do not claim hardware passes that were not run).

## License

Distributed under the **MIT License**. See [`LICENSE`](./LICENSE) for full text (`Copyright (c) 2026 Arnold Kaye`).

Bundled fonts (`Bebas Neue` and `DM Sans`) are distributed under their respective **SIL Open Font License (OFL)** files located in `android/app/src/main/assets/fonts/` and `web/app/fonts/`.

## Contact

- **Maintainer:** [@Kaye-Arnold](https://github.com/Kaye-Arnold)
- **Repository:** [Cadence-Voice-First-Daily-Accountability](https://github.com/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability)
- **Download Portal:** [cadence-voice-assistant.vercel.app](https://cadence-voice-assistant.vercel.app)

<p align="right"><a href="#readme-top">Back to top</a></p>
