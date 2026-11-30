# Cadence

A native, voice-first daily accountability app and its download website. Plan → Prompt → Act → Report → Reflect. Tasks, reports and reflections are stored locally in Room; the Android app does not require an account or network access.

## Android

Open `android/` in Android Studio with JDK 17 and Android SDK 34, or run:

```sh
cd android
./gradlew testDebugUnitTest lintDebug assembleRelease
```

The release build uses `android/keystore.properties` if configured; otherwise it is signed with the debug key. Debug-signed APKs are for evaluation only and cannot update a differently signed installation. Back up data before uninstalling or changing signing keys. Use the same private release key for all production updates.

Create a task with a future prompt, start it, then complete with a typed or on-device voice report and add a reflection. The exact state graph is enforced in SQLite triggers and checked by the repository. Snoozed and rescheduled tasks are terminal states under the specified state graph; they still receive their scheduled prompt, and a new task can be created to continue planning. Completed and skipped tasks can be rolled over to pending. Snooze is ten minutes from the action.

Alarms use exact scheduling when permitted, otherwise Android's inexact idle-compatible fallback. On reboot, time, timezone, and package changes, active prompts are re-registered, including missed prompts (which may fire immediately). Device manufacturers may still delay or suppress background work. A notification is always posted for a prompt, while TTS is best-effort. Android notification permission/channel settings, a TTS engine and voice audio volume affect delivery. Speech reports use on-device recognition only, timeout after four seconds, and always have an editable text fallback; device language/recognition services may be missing.

### TECNO POP 7 setup

1. Download the APK from the website or GitHub Releases. Allow installs from the browser/file manager if prompted.
2. Enable Cadence notifications in system app settings (Android 13+ also prompts for runtime permission).
3. Open Cadence and tap **Allow exact alarms** to grant Alarms & reminders. If unavailable, reminders can be late.
4. Open **battery settings** in Cadence, exempt it from battery optimization, and enable auto-start / exclude it from Phone Master, DuraSpeed and battery cleanup where present. Settings names vary by HiOS version.
5. Schedule a test prompt, lock the screen and verify delivery. Recheck settings after updates or reboot.

Performance targets (PSS <90 MB and cold start <1.2 s) and HiOS alarm survival require measurement on the actual device; these are goals, not verified guarantees. Offline voice and TTS depend on installed Android services.

## Website

```sh
cd web
npm ci
npm run dev
# npm run build
```

Set Vercel's root directory to `web`. The browser fetches the latest GitHub release from the public API, and shows its APK size, tag and direct download link. If no release exists or the API is unavailable/rate-limited, it links to the releases page instead. Google Fonts and the release fetch require internet; the Android app remains offline-first.

## CI and releases

`.github/workflows/release-apk.yml` tests, lints and builds on main, Android pull requests and version tags. Set all four repository secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` for release signing. If any are absent, the workflow uses debug signing. Push a tag matching `vMAJOR.MINOR.PATCH` to publish a GitHub Release with `cadence-android-latest.apk`. Protect the release key and never commit it.
