'use client';
import { useEffect, useState } from 'react';

type ReleaseAsset = { name: string; size: number; browser_download_url: string; digest?: string | null };
type ReleasePayload = { tag_name: string; html_url: string; assets: ReleaseAsset[] };
const API = 'https://api.github.com/repos/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability/releases/latest';
const RELEASES = 'https://github.com/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability/releases';
const NAME = 'cadence-android-latest.apk';
async function boundedFetch(url: string, parent: AbortSignal, headers?: HeadersInit): Promise<Response> {
  const controller = new AbortController();
  const abort = () => controller.abort();
  parent.addEventListener('abort', abort, { once: true });
  if (parent.aborted) abort();
  const timer = setTimeout(abort, 8000);
  try { return await fetch(url, { headers, cache: 'no-store', signal: controller.signal }); }
  finally { clearTimeout(timer); parent.removeEventListener('abort', abort); }
}
function isGitHubUrl(value: string): boolean {
  try { const url = new URL(value); return url.protocol === 'https:' && url.hostname === 'github.com'; }
  catch { return false; }
}

export function ReleaseDownload() {
  const [state, setState] = useState<{ release: ReleasePayload; apk: ReleaseAsset; sha: string | null } | null>(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);
  const [attempt, setAttempt] = useState(0);
  useEffect(() => {
    const controller = new AbortController();
    async function load() {
      setLoading(true); setError(''); setState(null);
      try {
        const response = await boundedFetch(API, controller.signal, { Accept: 'application/vnd.github+json' });
        if (!response.ok) throw new Error('The latest release could not be loaded.');
        const data: ReleasePayload = await response.json();
        if (!Array.isArray(data.assets) || typeof data.tag_name !== 'string') throw new Error('The release response was incomplete.');
        const apks = data.assets.filter(asset => asset.name === NAME);
        if (apks.length !== 1) throw new Error('The latest release does not contain the expected APK.');
        const apk = apks[0];
        if (!Number.isFinite(apk.size) || apk.size <= 0 || !isGitHubUrl(apk.browser_download_url) || !isGitHubUrl(data.html_url)) throw new Error('The release metadata was invalid.');
        let sha = /^sha256:([a-f0-9]{64})$/i.exec(apk.digest || '')?.[1]?.toLowerCase() ?? null;
        if (!sha) {
          const sidecar = data.assets.find(asset => asset.name === `${NAME}.sha256`);
          if (sidecar && isGitHubUrl(sidecar.browser_download_url)) {
            try {
              const checksumResponse = await boundedFetch(sidecar.browser_download_url, controller.signal);
              if (checksumResponse.ok) {
                const text = await checksumResponse.text();
                sha = /^([a-f0-9]{64})\s+\*?cadence-android-latest\.apk\s*$/i.exec(text)?.[1]?.toLowerCase() ?? null;
              }
            } catch { /* CORS, offline, or missing checksum: preserve APK link and show warning. */ }
          }
        }
        if (!controller.signal.aborted) setState({ release: data, apk, sha });
      } catch (reason) {
        if (!controller.signal.aborted) setError(reason instanceof Error && reason.name !== 'AbortError' ? reason.message : 'The release request timed out or could not be loaded.');
      } finally { if (!controller.signal.aborted) setLoading(false); }
    }
    void load();
    return () => controller.abort();
  }, [attempt]);
  return <section className="download-panel" id="download" aria-labelledby="download-title">
    <div className="download-panel__topline"><span className="status-dot" aria-hidden="true" />ANDROID RELEASE</div>
    <h2 id="download-title">Get Cadence.</h2>
    {loading ? <p className="download-meta" role="status">Checking the latest release…</p> : state ? <>
      <div className="release-facts"><div><span>VERSION</span><strong>{state.release.tag_name}</strong></div><div><span>APK SIZE</span><strong>{state.apk.size.toLocaleString()} bytes</strong></div></div>
      <a className="button button--primary button--full" href={state.apk.browser_download_url}>Download APK <span aria-hidden="true">↓</span></a>
      <p className="checksum"><strong>SHA-256</strong><br />{state.sha ? <code>{state.sha}</code> : 'Checksum unavailable. Open the release page to check the checksum file.'}</p>
      <p className="download-meta">Compare the downloaded file’s SHA-256 with this release checksum. This page does not verify the file for you.</p>
      {!state.sha && <button className="retry-button" type="button" onClick={() => setAttempt(n => n + 1)}>Retry checksum</button>}
      <a className="text-link" href={state.release.html_url} target="_blank" rel="noreferrer">View release notes and checksum ↗</a>
    </> : <>
      <p className="download-meta" role="status">{error}</p>
      <button className="button button--primary button--full" type="button" onClick={() => setAttempt(n => n + 1)}>Retry</button>
      <a className="text-link" href={RELEASES} target="_blank" rel="noreferrer">Open GitHub releases ↗</a>
    </>}
    <p className="download-footnote">Free · Local data · No account required</p>
  </section>;
}
