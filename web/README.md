# Cadence download site

Run `npm ci`, `npm run lint`, `npm run build`, and `npm run typecheck`. For Vercel, use `web` as the project root. Fonts are bundled locally under `app/fonts` with SIL OFL license files.

The hero queries the public latest-release API, selects `cadence-android-latest.apk`, shows its size in bytes and GitHub SHA-256 digest (or the release's checksum sidecar), and links directly to the asset. The user must independently compare the downloaded file's checksum and signing fingerprint. API failure, missing assets, missing digest and CORS are handled with retry and GitHub release links. The website requires a connection; the Android app's core does not.
