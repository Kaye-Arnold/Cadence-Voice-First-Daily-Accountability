<a id="readme-top"></a>

<div align="center">

<h1>CADENCE•</h1>

<p>
  <strong>Voice-first, offline-first daily accountability for Android — plus its Next.js release site.</strong>
</p>

<p>
  <em>Daily accountability, without the noise. Consistency is built by returning, not by never falling behind.</em>
</p>

<p>
  <a href="https://github.com/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability/actions/workflows/release-apk.yml">
    <img src="https://github.com/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability/actions/workflows/release-apk.yml/badge.svg" alt="Android CI and APK release status" />
  </a>
  <a href="./LICENSE">
    <img src="https://img.shields.io/badge/License-MIT-465D91.svg" alt="MIT License" />
  </a>
  <a href="./android/app/build.gradle.kts">
    <img src="https://img.shields.io/badge/Android-API%2031%2B%20(Target%2035)-2E6B4F.svg" alt="Android API 31+ Target 35" />
  </a>
  <a href="./android/app/src/main/AndroidManifest.xml">
    <img src="https://img.shields.io/badge/Network-No%20INTERNET%20Permission-586071.svg" alt="Offline-First No Internet Permission" />
  </a>
  <a href="./web/package.json">
    <img src="https://img.shields.io/badge/Release%20Site-Next.js%2015-10131B.svg" alt="Next.js 15 Release Site" />
  </a>
</p>

<!-- [TODO: Add latest GitHub Release badge once a signed vMAJOR.MINOR.PATCH tag is published] -->

<p>
  <a href="#brand-mnemonic"><strong>Brand Mnemonic</strong></a>
  &nbsp;·&nbsp;
  <a href="#mobile-ui-preview">UI Preview</a>
  &nbsp;·&nbsp;
  <a href="#getting-started">Getting Started</a>
  &nbsp;·&nbsp;
  <a href="./docs/DESIGN_AND_ARCHITECTURE.md">Architecture</a>
  &nbsp;·&nbsp;
  <a href="./docs/DEVICE_VALIDATION.md">Device Validation</a>
  &nbsp;·&nbsp;
  <a href="./docs/RELEASE_VERIFICATION.md">Release Verification</a>
  &nbsp;·&nbsp;
  <a href="https://github.com/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability/issues">Report Bug / Request Feature</a>
</p>

<p>
  <sub>
    <strong>Live Download Site:</strong> <code>[TODO: Add deployed Vercel URL once live]</code>
    &nbsp;·&nbsp;
    <strong>Interactive Local Screen Preview:</strong> <a href="./docs/preview-wrapper.html"><code>docs/preview-wrapper.html</code></a>
  </sub>
</p>

</div>

---

> [!IMPORTANT]
> **Build & Hardware Validation Status**
> A passing CI build or a high-priority notification is **not** a delivery guarantee. Android and OEM layers (such as TECNO HiOS) can delay alarms or suppress notifications under battery saver, force-stop, or background restrictions. Follow the [TECNO POP 7 / BF6 device validation protocol](./docs/DEVICE_VALIDATION.md) on real hardware before relying on Cadence for critical reminders. The `<90 MB` PSS and `<1.2 s` cold-start thresholds are **unverified acceptance targets**, not proven measurements.

---

<details>
<summary><strong>Table of Contents</strong></summary>

1. [About The Project](#about-the-project)
2. [Brand Mnemonic](#brand-mnemonic)
3. [Mobile UI Preview](#mobile-ui-preview)
4. [Key Capabilities & Engineering Guarantees](#key-capabilities--engineering-guarantees)
5. [Built With](#built-with)
6. [Architecture, Storage & Reminder Behavior](#architecture-storage--reminder-behavior)
7. [Getting Started](#getting-started)
   - [Prerequisites](#prerequisites)
   - [Android App (`android/`)](#android-app-android)
   - [Release Website (`web/`)](#release-website-web)
   - [Release Scripts & Verification (`scripts/`)](#release-scripts--verification-scripts)
8. [Usage](#usage)
   - [Daily Accountability Loop](#daily-accountability-loop)
   - [Local UI Preview Wrapper](#local-ui-preview-wrapper)
9. [Release Signing & APK Verification](#release-signing--apk-verification)
10. [Roadmap & Validation Status](#roadmap--validation-status)
11. [Contributing](#contributing)
12. [License](#license)
13. [Contact](#contact)

</details>

---

## About The Project

**Cadence** is an offline-first Android daily accountability companion (`dev.cadence.app`) paired with a static/App Router Next.js download site (`web/`).

- **Local by default:** Tasks, drafts, completion reports, and daily reflections stay in an on-device Room/SQLite database. The Android manifest declares **no `INTERNET` permission** and disables Android cloud backup (`android:allowBackup="false"`).
- **Voice-optional, never voice-blocked:** Push-to-talk task entry and spoken reminders use device-provided offline speech recognition and TTS when available, falling back cleanly to manual typing and silent notifications without blocking the user.
- **No accounts, no cloud sync, no streak shame:** Cadence centers on a calm five-part loop — **Plan → Prompt → Act → Report → Reflect** — with honest reminder states and explicit recovery actions.

<sub>Source baseline: the <code>cadence-monorepo</code> revision supplied in <code>Kaye-Arnold/Agentic-Bucket</code> (commit <code>7f1ac98</code>).</sub>

<p align="right">(<a href="#readme-top">back to top</a>)</p>

---

## Brand Mnemonic

<div align="center">
  <p>
    <a href="https://res.cloudinary.com/bjjgeohk/video/upload/v1797394517/cadence_brand_mnemonic_djwol7.mp4">
      <img src="https://img.shields.io/badge/%E2%96%B6%20Watch%20Cadence%20Brand%20Mnemonic-MP4%20%C2%B7%20Streams%20on%20Demand-465D91?style=for-the-badge" alt="Watch Cadence Brand Mnemonic (MP4)" />
    </a>
  </p>
  <p>
    <sub>
      GitHub strips external <code>&lt;video autoplay loop&gt;</code> embeds inside <code>README.md</code>, so this link opens the MP4 directly on demand. The download portal (<code>web/</code>) plays the same mnemonic in a muted, viewport-gated autoplay loop.
      <br />
      <a href="https://res.cloudinary.com/bjjgeohk/video/upload/v1797394517/cadence_brand_mnemonic_djwol7.mp4">Open <code>cadence_brand_mnemonic_djwol7.mp4</code> ↗</a>
    </sub>
  </p>
</div>

<p align="right">(<a href="#readme-top">back to top</a>)</p>

---

## Mobile UI Preview

> **[TODO: Capture framed mobile screenshots into `./docs/screenshots/`]**
> GitHub strips `<style>`, `<script>`, and `<iframe>` elements inside `README.md`, so the framed mobile previews below reference static PNG captures exported from [`docs/preview-wrapper.html`](./docs/preview-wrapper.html). Open that file locally in a browser to inspect all 5 screens interactively in Light and Dark modes and capture the exact filenames below.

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

<p align="right">(<a href="#readme-top">back to top</a>)</p>

---

## Key Capabilities & Engineering Guarantees

| Pillar | What Cadence Does | Honest Boundary |
|---|---|---|
| **Offline-First Core** | Stores tasks, reports, drafts, and reflections locally in Room (`cadence.db`). No `INTERNET` permission, no accounts, no cloud sync. | `android:allowBackup="false"` — there is no account recovery or cloud backup. |
| **Voice & Text Parity** | Uses Android on-device `RecognitionService` and `TTS_SERVICE` when offline models exist; typing stays immediately available. | Speech depends on device-installed offline models; TTS init is bounded to 2.5 s and is not the delivery mechanism. |
| **Local Reminders** | Schedules reminders via `AlarmManager` with boot, clock, timezone, package-update, and exact-alarm reconciliation. | Exact alarm permission is checked before scheduling; inexact fallback, DND, force-stop, and HiOS limits can delay or suppress alerts. |
| **State & History Integrity** | SQLite triggers + compare-and-set DAO enforce valid task transitions and append immutable completion reports in one transaction. | A crash between Android accepting `notify()` and Room committing the outcome may trigger an explicit retry. |
| **Verifiable Distribution** | Release workflow enforces monotonic semantic tags, fail-closed release signing, SHA-256 sidecars, and `verify_apk.py` signer checks. | A checksum detects corruption only; users must independently verify the signing certificate with `apksigner`. |

<p align="right">(<a href="#readme-top">back to top</a>)</p>

---

## Built With

### Android Application (`android/`)

| Component | Technology / Version (Verified) |
|---|---|
| Language & Compiler | Kotlin `2.0.21`, JDK `17`, Gradle `8.9`, Android Gradle Plugin `8.7.3` |
| UI Framework | Jetpack Compose (`androidx.compose:compose-bom:2024.12.01`), Material 3 |
| Local Persistence | AndroidX Room `2.6.1` with KSP (`2.0.21-1.0.28`), SQLite triggers |
| Scheduling & Alerts | Android `AlarmManager`, `BroadcastReceiver` (`AlarmReceiver`, `AlarmBootReceiver`) |
| SDK Targets | `minSdk = 31` (Android 12), `targetSdk = 35`, `compileSdk = 35` |
| Typography | Locally bundled `Bebas Neue` & `DM Sans` (SIL OFL licenses in `android/app/src/main/assets/fonts/`) |

### Download Website (`web/`) & Release Tooling (`scripts/`)

| Component | Technology / Version (Verified) |
|---|---|
| Web Framework | Next.js `15.5.29` (App Router), React `19.1.1`, TypeScript `^5.9.2` |
| Web Verification | ESLint `^9.32.0`, `tsc --noEmit`, Node `22` (`node --test tests/release.test.mjs`) |
| Release Verification | Python `3.11+` (`scripts/release_version.py`, `scripts/verify_apk.py`, `unittest`) |
| CI / CD | GitHub Actions ([`.github/workflows/release-apk.yml`](./.github/workflows/release-apk.yml)) |

<p align="right">(<a href="#readme-top">back to top</a>)</p>

---

## Architecture, Storage & Reminder Behavior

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

<p align="right">(<a href="#readme-top">back to top</a>)</p>

---

## Getting Started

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
- **Fonts & Metadata:** `Bebas Neue` and `DM Sans` are bundled locally under `web/app/fonts/` with their SIL OFL licenses. The hero queries GitHub's latest release API for `cadence-android-latest.apk`, displays its version, byte size, and SHA-256 digest (or checksum sidecar) when available, and provides retry + GitHub Releases fallback links. The website requires network access; the Android core does not.

### Release Scripts & Verification (`scripts/`)

Run the Python release-script unit tests from the repository root:

```sh
python3 -m unittest discover -s scripts/tests -v
```

Validate a proposed semantic release tag without creating a tag:

```sh
python3 scripts/release_version.py vMAJOR.MINOR.PATCH
```

<p align="right">(<a href="#readme-top">back to top</a>)</p>

---

## Usage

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

<p align="right">(<a href="#readme-top">back to top</a>)</p>

---

## Release Signing & APK Verification

CI ([`.github/workflows/release-apk.yml`](./.github/workflows/release-apk.yml)) runs Android unit tests & lint, Python release-validation tests, and web lint/tests/build/typecheck on pull requests and `main`.

- **Tagging & Version Codes:** Pushing a tag matching `vMAJOR.MINOR.PATCH` triggers release publishing **only after** both `android` and `web` jobs pass and **all** required secrets (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`) are valid. Version codes are derived as `major * 1_000_000 + minor * 1_000 + patch` (`major ≤ 2099`, `minor/patch ≤ 999`; local default `1000000` / `1.0.0`). CI rejects tags that are not strictly newer than existing semantic tags.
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

> **Trusted Signing Certificate SHA-256:** `[TODO: Publish independently verified production certificate SHA-256 fingerprint after initial signed release]`
> A checksum detects download corruption only; it does not authenticate a maliciously replaced APK + checksum pair. Follow [`docs/RELEASE_VERIFICATION.md`](./docs/RELEASE_VERIFICATION.md) before publishing any release.

<p align="right">(<a href="#readme-top">back to top</a>)</p>

---

## Roadmap & Validation Status

Tracked strictly against [`docs/DEVICE_VALIDATION.md`](./docs/DEVICE_VALIDATION.md) and [`docs/RELEASE_VERIFICATION.md`](./docs/RELEASE_VERIFICATION.md):

- [x] Offline-first Android core (`dev.cadence.app`) with Room `v1 → v4` migrations, SQLite transition triggers, immutable report history, and local creation drafts
- [x] Reminder delivery outcome tracking (`PENDING`, `CLAIMED`, `SUBMITTED`, `UNAVAILABLE`, `RECOVERY`, `MISSED`, `LEGACY_UNKNOWN`) and reconciliation across boot/time/timezone/permission broadcasts
- [x] Next.js 15 download site (`web/`) with local fonts, GitHub Release metadata validation, and release unit tests
- [x] Self-contained mobile screen preview wrapper (`docs/preview-wrapper.html`)
- [ ] `[TODO]` Capture framed Light & Dark screenshots into `./docs/screenshots/` for this README
- [ ] **M1 / M2 / M3 / v1.0.0 hardware regression checks** on API 31+ / TECNO POP 7 (BF6) — *pending*
- [ ] **M4 signed release & end-to-end distribution gate** ([`docs/RELEASE_VERIFICATION.md`](./docs/RELEASE_VERIFICATION.md)) — *pending*
- [ ] **M5 seven-day offline dogfooding gate** on TECNO POP 7 / BF6 ([`docs/DEVICE_VALIDATION.md`](./docs/DEVICE_VALIDATION.md)) — *NOT RUN*

<p align="right">(<a href="#readme-top">back to top</a>)</p>

---

## Contributing

Contributions that preserve Cadence's offline-first design and honest reliability boundaries are welcome:

1. Fork the repository and create a feature branch from `main`.
2. Keep the Android core free of `INTERNET` permissions, hosted backends, and silent fallback signing.
3. Run local checks before opening a Pull Request:
   - `python3 -m unittest discover -s scripts/tests -v`
   - `cd android && ./gradlew testDebugUnitTest lintDebug assembleDebug`
   - `cd web && npm ci && npm run lint && npm run test:release && npm run build && npm run typecheck`
4. Open a Pull Request describing the change and any on-device verification performed (do not claim hardware passes that were not run).

<p align="right">(<a href="#readme-top">back to top</a>)</p>

---

## License

Distributed under the **MIT License**. See [`LICENSE`](./LICENSE) for full text (`Copyright (c) 2026 Arnold Kaye`).

Bundled fonts (`Bebas Neue` and `DM Sans`) are distributed under their respective **SIL Open Font License (OFL)** files located in `android/app/src/main/assets/fonts/` and `web/app/fonts/`.

<p align="right">(<a href="#readme-top">back to top</a>)</p>

---

## Contact

- **Repository:** [Kaye-Arnold/Cadence-Voice-First-Daily-Accountability](https://github.com/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability)
- **Maintainer:** [@Kaye-Arnold](https://github.com/Kaye-Arnold)
- **Additional Contact:** `[TODO: Add preferred email or project discussion link if desired]`

<p align="right">(<a href="#readme-top">back to top</a>)</p>
