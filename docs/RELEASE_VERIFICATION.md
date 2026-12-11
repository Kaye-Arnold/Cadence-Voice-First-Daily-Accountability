# Release verification — M4 checklist

This is a procedure, not evidence of a passed gate. Do not publish a tag, GitHub Release, or production APK until M4 is verified and the separate M5 BF6 acceptance gate is satisfied. Do not paste or commit private signing keys or passwords. The Android app remains offline-first; release checks are developer tooling.

## Local and automated checks (no tag or production key)

- From the repository root, run `python3 -m unittest discover -s scripts/tests -v` and `node --test web/tests/release.test.mjs` (or `npm run test:release` from `web`). CI runs both suites and waits for both the Android and web jobs before publishing. The web tests use mock metadata; they do not prove the live site or a real download works.
- Run `cd android && ./gradlew testDebugUnitTest lintDebug assembleDebug`, then `./gradlew connectedDebugAndroidTest` on an API 31+ Android emulator/device. The latter exercises Room migration and reliability tests, not real TECNO/HiOS behavior.
- Without signing inputs, `./gradlew assembleRelease` should fail before packaging; debug signing must not be used for the release application ID. The debug package is `dev.cadence.app.debug`, separate from `dev.cadence.app`.
- Derive and validate the proposed version without creating a tag: `python3 scripts/release_version.py vMAJOR.MINOR.PATCH`. Fetch all real tags first; compare the resulting version code with any distributed `dev.cadence.app` APK. The script cannot know what users actually installed. A proposed public version must be strictly greater than the previous one.

## Signed artifact verification (pending; private inspection only)

Have the release owner use a legitimately obtained, signed candidate and an independently trusted certificate SHA-256 fingerprint; do not infer trust from a checksum or from the APK itself. Supply the proposed code obtained above. The command needs Android SDK build-tools (`apksigner` and `aapt`) on `PATH` and Python 3.11+. It verifies the exact filename, sidecar SHA-256, signature, expected fingerprint, app ID, and version code:

```sh
python3 scripts/verify_apk.py \
  --apk /path/to/cadence-android-latest.apk \
  --checksum /path/to/cadence-android-latest.apk.sha256 \
  --expected-fingerprint "$TRUSTED_CERT_SHA256" \
  --expected-version-code "$PROPOSED_VERSION_CODE" \
  --previous-apk /path/to/previous-genuine-dev-cadence-app.apk
```

Omit `--previous-apk` only for an initial installation; the script will explicitly say upgrade compatibility was not checked. It rejects different application IDs, non-increasing codes, multiple signers and differing fingerprints. It is deliberately conservative about signing-key rotation. This metadata/signature comparison is **not** proof of a successful device upgrade. Test an in-place upgrade of a genuine previous `dev.cadence.app` installation with its data retained. The older `com.cadence.accountability` is a different app and cannot silently upgrade or access that data. Independently compare the debug and release certificate fingerprints; do not reuse a debug key for production.

## End-to-end distribution gate (pending)

After explicit release authorization and only when tagging is allowed, verify the actual GitHub release contains exactly `cadence-android-latest.apk` and its `.sha256` sidecar; download both and repeat the checks above. Exercise the deployed website, follow its download link, compare the downloaded bytes with the sidecar and the trusted signing fingerprint, and test missing assets/digest, offline/rate-limit and retry paths. A checksum fetched from the same release as an APK detects corruption, not a malicious replacement. No real release asset or deployed website download has been validated by mock tests.

Record the candidate commit, tag/version code, certificate fingerprint and trust source, APK SHA-256, previously installed APK version/identity, device OS, upgrade observations, artifact and website URLs, and pass/fail date. Never record private keys or passwords. Device-specific BF6 acceptance remains the independent [M5 protocol](DEVICE_VALIDATION.md).
