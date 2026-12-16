# TECNO POP 7 / BF6 validation gate

**Target:** TECNO POP 7, model BF6, Android 12, HiOS V11.0.0, 2 GB physical RAM.

This document is a test protocol, not a claim that the tests have already passed. Run it on the exact device and firmware used for acceptance. Do not count emulator results as hardware evidence.

## Seven-day dogfooding gate

Run the complete daily loop for seven consecutive calendar days with mobile data and Wi-Fi disabled for the whole test window:

1. Create at least one scheduled task each morning and verify the task appears in Room-backed UI after force-closing and reopening the app.
2. Receive the local reminder at its scheduled time; record exact/inexact mode and observed delay.
3. Use at least one voice interaction when an offline recognizer is available; confirm the manual input field is available immediately when offline speech is unavailable or fails.
4. Exercise `Start`, `Done`, `Snooze +10m`, `Skip`, one-hour reschedule, and `Reopen tomorrow` at least once over the seven days.
5. Complete the evening wrap-up and verify counts match the current task states.
6. Reboot at least once, change the device clock, and change timezone (record before/after local time) to verify active alarms re-register.
7. Test notification denial, exact-alarm denial, DND, silent mode, and offline speech failure using the fallback matrix below.

### Acceptance criteria

- **Seven consecutive days** of the full daily loop on the target BF6.
- **Zero missed critical reminders** while app notifications are enabled, required permissions are granted, the phone is powered on, and the device is not force-stopped.
- No crash, task loss, illegal state transition, duplicate task alarm, or corrupted task state across reboot/time-change cases.
- Every permission-denial path degrades honestly and remains usable.
- `dumpsys meminfo dev.cadence.app` PSS stays under 90 MB during ordinary dashboard/task/reminder use.
- First Cadence frame appears within 1.2 seconds over at least ten measured launches after one warm-up launch. Record the intentional mnemonic playback time separately from time-to-first-frame and time-to-interactive dashboard.

The last two resource thresholds are acceptance targets, not guarantees. Record the measurement tool, Android build number, sample count, minimum, median, maximum, and PSS sample conditions.

## Fallback verification log

Record one row per test run. Attach screenshots or screen recordings where possible, plus `adb logcat` snippets and a timestamp. Redact personal task content before sharing evidence.

| Case | Setup | Expected behavior | Evidence to record | Result |
|---|---|---|---|---|
| Notifications denied | Deny Android notification permission / disable Cadence channel | TTS may still speak only when enabled and permitted; no notification is falsely reported as delivered. UI setup link remains available. | Permission state, channel state, alarm timestamp, observed audio | Pending |
| Exact alarm denied | Revoke “Alarms & reminders” special access | `canScheduleExactAlarms()` is false; `setAndAllowWhileIdle()` is used. UI does not promise exact-second delivery. | Settings screenshot, logcat, scheduler precision, delay | Pending |
| Exact alarm granted | Grant special access and schedule a near-future task | Exact scheduling path is selected and task prompt appears. | Settings screenshot, scheduled time, received time | Pending |
| Offline speech unavailable | Disable data/Wi-Fi and ensure no offline speech model/provider is available | The UI explains that the on-device recognizer/model is unavailable; manual input stays usable and no audio is sent to a hosted service. | Network toggles, UI recording, recognition result/time | Pending |
| Offline speech failure | Start recognition, then trigger no-match, timeout, permission denial and provider error | The listening state ends with a reason-specific message; user can retry or type and save. | Error class, elapsed time, UI recording | Pending |
| Voice task parsing | Dictate “Read 10 pages tomorrow at 6 pm” and “Walk in 30 minutes” | Title/time are filled into the Loop draft; no task is created until the user reviews and confirms. Verify parsed local times and timezone. | Transcript, draft values, Room rows before/after confirmation | Pending |
| TTS opt-out | Turn off Spoken reminders | No spoken reminder; notification path is attempted. | Toggle state, notification state | Pending |
| DND / silent | Enable DND, then silent/vibrate mode | TTS is suppressed when detectable; notification obeys channel/DND policy. Cadence does not force audio. | DND/ringer settings, audio observation, notification state | Pending |
| Reboot | Schedule active pending/snoozed/rescheduled task, restart phone | Receiver reads Room and re-registers eligible alarms after boot. | Reboot time, logcat, alarm arrival | Pending |
| Clock/timezone | Change clock and timezone | Receiver re-registers alarms using persisted epoch time. | Before/after device zone, alarm schedule, observed delivery | Pending |
| Mnemonic splash online | Launch Cadence on Wi-Fi/mobile data | Mnemonic begins if it is ready promptly; sound is off by default, Sound on / Skip work, and startup leaves the splash within 1.2 seconds regardless of buffering or clip length. | Screen recording, audio state, time-to-first-frame and time-to-interactive | Pending |
| Mnemonic splash offline | Disable Wi-Fi/mobile data before launch | Local animated splash appears immediately; the app leaves it within 1.2 seconds without waiting for the stream. | Network state, screen recording, startup timing | Pending |
| HiOS background controls | Compare default settings with battery/Auto-start exemptions | Record whether HiOS delays or blocks reminders; document exact UI labels for V11.0.0. | Settings screenshots, timestamps | Pending |

## Suggested measurement commands

With USB debugging enabled:

```bash
adb shell dumpsys meminfo dev.cadence.app
adb shell am force-stop dev.cadence.app
adb shell am start -W -n dev.cadence.app/.MainActivity
adb logcat -d -s ActivityTaskManager AlarmManager Cadence
```

For cold-start timing, clear the process before each sample and record `TotalTime` / `WaitTime` from `am start -W`. Do not clear app data between every run unless separately testing first-run behavior. `dumpsys alarm` can help inspect registered alarms; exact internal output varies by Android build.

## Sign-off log

- Device model / build fingerprint:
- HiOS build:
- App version / APK SHA-256:
- Test start date:
- Test end date:
- Consecutive days completed:
- Critical reminders scheduled / received / missed:
- Median / max reminder delay:
- Median / max cold start:
- PSS min / median / max:
- Fallback matrix completed by:
- Final status: **NOT RUN**

## Revision 2 migration, scheduling and distribution checks

These checks are **pending until performed** on real hardware and a clean CI build; do not record a pass based solely on this document.

- Install a genuine `dev.cadence.app` v1 build with a known signing key. Create future, past, and completed tasks; upgrade in place to the new build signed with the same key. Verify all titles, times, categories and states survive; old past tasks do not replay. Save a report and daily reflection, restart, and verify both persist.
- Trigger an alarm twice with the same scheduled instant; confirm one claim. Reschedule immediately before delivery and confirm the old intent cannot claim the new time. Test concurrent state changes and trigger rejection with `connectedDebugAndroidTest`.
- Kill the app process while a future alarm is pending. Confirm a tappable notification is attempted before optional speech. Test missing TTS language, muted audio, denied notifications and exact alarms. Repeat under HiOS battery and auto-start restrictions. Note that process death between claim and post may still lose an alert.
- Reboot with reminders less than and more than 15 minutes overdue; verify the documented grace policy. Change clock, timezone and date and keep the dashboard open through midnight; verify today's list and reflection day refresh.
- At default and increased system font sizes, scroll the entire setup and wrap-up screens and operate every button on BF6. Test screen-reader focus and 48 dp targets.
- Build two releases with the same signing key and successive semantic tags. Confirm the version codes increase, the second APK upgrades in place, and an unsigned/misconfigured tag job fails without creating a release. Independently compare APK SHA-256 and certificate fingerprints.
- Test the web hero for successful metadata, absent APK, unavailable digest, API rate limiting/offline, and retry. Confirm the exact named APK is selected and the displayed checksum matches the release file. Test keyboard and narrow screens.

## M1/M2 reliability regression gate (not yet run)

- On Android 12 and 13+, deny notification permission or disable the app/channel, fire an alarm, and verify `UNAVAILABLE`, not `SUBMITTED`; re-enable notifications and use Retry. Check that a submitted notification is not described as user-visible delivery.
- Interrupt the process after claim and before outcome recording. After the lease and app restart, verify `RECOVERY` and explicit retry. Reboot and clock-change cases, duplicate intents, stale alarms and the documented grace period must be exercised on BF6.
- Test a v2 database with previously claimed reminders; migration must label those outcomes `LEGACY_UNKNOWN`. Verify no automatic replay and confirm explicit retry.
- Test Done with normal, empty, stale and failing reports. Verify one atomic status/report write, no partial completion, and unchanged fields on failure. Run `connectedDebugAndroidTest` against API 31+ before merging.

## M3 task visibility and draft recovery (not yet run)

- With mobile data off, create tasks for earlier today, a prior day, and several future days. Check the Today view and Upcoming/Overdue lists at the due-time boundary, midnight, and after changing time zone. Verify all remain actionable and display their full local dates.
- Complete a task twice with different reports, reopening it between completions. Verify it remains discoverable in History after reopening and that report history shows both records in newest-first order; check skipped and migrated legacy tasks too.
- Type a task and time, navigate away and back, then restart the app after the draft has persisted. Confirm both fields return. Test invalid input and an injected database failure: the draft must remain; a successful creation must not leave a duplicate draft or duplicate task.
- Simulate failure after task insertion but during alarm scheduling: the UI must say the task was saved and avoid encouraging a duplicate submission. Verify alarm recovery on the next app start.
- Run `connectedDebugAndroidTest` for the v3→v4 migration, transactional draft creation, history queries and earlier M1/M2 regression tests. This section is a test plan, not evidence of execution.

## v1.0.0 task and reminder regression checks (not yet run)

- Set a future custom date and time with both the device's 12-hour and 24-hour settings. Cancel either picker and check that the old time remains. Try a past time and confirm the draft is retained without creating a task.
- With two tasks, make the earlier one in progress and leave the second pending. Check that the hero still names the earlier task and the quick check-in does not offer actions for a different task. When the hero names a pending task, check that all three check-in actions target it.
- Schedule two near-future tasks. Dismiss one task's Delete confirmation and verify its data and alarm remain. Confirm deletion before its reminder is due, leave the other task as a control, and check that only the control alerts. Repeat for a task with a posted notification and for a task with saved reports. The deleted task must stay absent from Today and the browser after restart; its notification must be removed and no future alarm should be restored after reboot. Already-started speech is not retractable.
