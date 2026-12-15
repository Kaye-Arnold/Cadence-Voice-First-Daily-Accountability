export const APK_NAME = 'cadence-android-latest.apk';
const base = '/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability/releases';

function exactGitHubPath(value, path) {
  try {
    const url = new URL(value);
    return url.protocol === 'https:' && url.hostname === 'github.com' && !url.port && !url.username && !url.password &&
      !url.search && !url.hash && url.pathname === path;
  } catch { return false; }
}

/** Validate metadata used by the website; this does not download or verify APK bytes. */
export function selectRelease(data) {
  if (!data || !Array.isArray(data.assets) || typeof data.tag_name !== 'string' ||
      !/^v(0|[1-9]\d*)\.(0|[1-9]\d*)\.(0|[1-9]\d*)$/.test(data.tag_name) ||
      data.draft === true || data.prerelease === true ||
      (data.body != null && typeof data.body !== 'string')) {
    throw new Error('The release response was incomplete or has an invalid latest release.');
  }
  const tag = data.tag_name;
  if (!exactGitHubPath(data.html_url, `${base}/tag/${tag}`)) throw new Error('The release metadata was invalid.');
  const apks = data.assets.filter(asset => asset && asset.name === APK_NAME);
  if (apks.length !== 1) throw new Error('The latest release does not contain the expected APK.');
  const apk = apks[0];
  if (!Number.isSafeInteger(apk.size) || apk.size <= 0 ||
      !exactGitHubPath(apk.browser_download_url, `${base}/download/${tag}/${APK_NAME}`)) {
    throw new Error('The release metadata was invalid.');
  }
  const sidecars = data.assets.filter(asset => asset && asset.name === `${APK_NAME}.sha256`);
  const sidecarUrl = sidecars.length === 1 &&
    exactGitHubPath(sidecars[0].browser_download_url, `${base}/download/${tag}/${APK_NAME}.sha256`)
    ? sidecars[0].browser_download_url : null;
  const sha = typeof apk.digest === 'string' ? /^sha256:([a-f0-9]{64})$/i.exec(apk.digest)?.[1]?.toLowerCase() ?? null : null;
  return { release: data, apk, sha, sidecarUrl };
}

export function parseSidecar(text) {
  return /^([a-f0-9]{64})[ \t]+\*?cadence-android-latest\.apk[ \t]*(?:\r?\n)?$/i.exec(text)?.[1]?.toLowerCase() ?? null;
}
