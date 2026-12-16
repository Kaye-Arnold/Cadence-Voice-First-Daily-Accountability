import test from 'node:test';
import assert from 'node:assert/strict';
import { selectRelease, parseSidecar, APK_NAME } from '../lib/release.mjs';

const sha = 'ab'.repeat(32);
const base = 'https://github.com/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability/releases';
function payload() {
  return { tag_name: 'v1.2.3', name: 'Cadence 1.2.3', html_url: `${base}/tag/v1.2.3`,
    body: '## What is new?\n- A calmer daily loop.', published_at: '2026-12-15T08:00:00Z', draft: false, prerelease: false, assets: [
    { name: APK_NAME, size: 123, browser_download_url: `${base}/download/v1.2.3/${APK_NAME}`, digest: `sha256:${sha}` },
    { name: `${APK_NAME}.sha256`, size: 90, browser_download_url: `${base}/download/v1.2.3/${APK_NAME}.sha256` }
  ] };
}

test('selects the exact repository, tag and APK and its sha256 digest', () => {
  const chosen = selectRelease(payload());
  assert.equal(chosen.apk.name, APK_NAME);
  assert.equal(chosen.sha, sha);
  assert.equal(chosen.sidecarUrl, `${base}/download/v1.2.3/${APK_NAME}.sha256`);
  assert.match(chosen.release.body, /A calmer daily loop/);
  assert.equal(chosen.release.published_at, '2026-12-15T08:00:00Z');
});
test('rejects missing, duplicate, invalid or cross-repository APK metadata', () => {
  for (const mutate of [
    p => { p.assets = []; },
    p => { p.assets.push(p.assets[0]); },
    p => { p.assets[0].size = 0; },
    p => { p.assets[0].browser_download_url = 'https://github.com/another/repo/releases/download/v1.2.3/cadence-android-latest.apk'; },
    p => { p.assets[0].browser_download_url = `${base}/download/v1.2.4/${APK_NAME}`; },
    p => { p.html_url = `${base}/tag/v1.2.4`; },
    p => { p.tag_name = 'v1.2.3-rc1'; },
    p => { p.prerelease = true; },
    p => { p.draft = true; },
    p => { p.body = { markdown: 'not a string' }; },
  ]) {
    const data = payload(); mutate(data);
    assert.throws(() => selectRelease(data));
  }
});
test('missing or invalid sidecar does not remove the valid APK link', () => {
  const data = payload(); data.assets[0].digest = null;
  data.assets[1].browser_download_url = 'https://github.com/other/repo/file';
  const chosen = selectRelease(data);
  assert.equal(chosen.sha, null);
  assert.equal(chosen.sidecarUrl, null);
  assert.equal(chosen.apk.name, APK_NAME);
});
test('accepts only an exact checksum sidecar line', () => {
  assert.equal(parseSidecar(`${sha.toUpperCase()}  ${APK_NAME}\n`), sha);
  assert.equal(parseSidecar(`${sha} *${APK_NAME}\n`), sha);
  assert.equal(parseSidecar(`${sha}  different.apk\n`), null);
  assert.equal(parseSidecar(`${sha}  ${APK_NAME}\n${sha}  second.apk\n`), null);
});
