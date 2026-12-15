'use client';
import { useEffect, useState } from 'react';
import { selectRelease, parseSidecar, type ReleasePayload, type ReleaseAsset } from '../lib/release.mjs';

const API = 'https://api.github.com/repos/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability/releases/latest';
const RELEASES = 'https://github.com/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability/releases';
async function boundedFetch(url: string, parent: AbortSignal, headers?: HeadersInit): Promise<Response> {
  const controller = new AbortController();
  const abort = () => controller.abort();
  parent.addEventListener('abort', abort, { once: true });
  if (parent.aborted) abort();
  const timer = setTimeout(abort, 8000);
  try { return await fetch(url, { headers, cache: 'no-store', signal: controller.signal }); }
  finally { clearTimeout(timer); parent.removeEventListener('abort', abort); }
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
        const data: unknown = await response.json();
        const { release, apk, sha: digest, sidecarUrl } = selectRelease(data);
        let sha = digest;
        if (!sha && sidecarUrl) {
          try {
            const checksumResponse = await boundedFetch(sidecarUrl, controller.signal);
            if (checksumResponse.ok) sha = parseSidecar(await checksumResponse.text());
          } catch { /* CORS, offline, or missing checksum: preserve APK link and show warning. */ }
        }
        if (!controller.signal.aborted) setState({ release, apk, sha });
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
      <a className="button button--primary button--full" href={state.apk.browser_download_url}>Download latest APK <span aria-hidden="true">↓</span></a>
      <p className="checksum"><strong>SHA-256</strong><br />{state.sha ? <code>{state.sha}</code> : 'Checksum unavailable. Open the release page to check the checksum file.'}</p>
      <p className="download-meta">Compare the downloaded file’s SHA-256 with this release checksum. This page does not verify the file for you.</p>
      {!state.sha && <button className="retry-button" type="button" onClick={() => setAttempt(n => n + 1)}>Retry checksum</button>}
      <a className="text-link" href={state.release.html_url} target="_blank" rel="noreferrer">View release notes and checksum ↗</a>
    </> : <>
      <p className="download-meta" role="status">{error}</p>
      <button className="button button--primary button--full" type="button" onClick={() => setAttempt(n => n + 1)}>Retry</button>
      <a className="text-link" href={RELEASES} target="_blank" rel="noreferrer">Open GitHub releases ↗</a>
    </>}
    <aside className="update-guidance" aria-label="How to update Cadence without uninstalling">
      <div className="update-guidance__topline">
        <span>ALREADY USING CADENCE?</span>
        <span className="update-guidance__badge">NO UNINSTALL</span>
      </div>
      <h3>Update in place.</h3>
      <p>Keep Cadence installed. Open the downloaded APK and confirm <strong>Update</strong>. Your saved tasks and reflections stay on this phone.</p>
      <ol className="update-guidance__steps">
        <li><span>01</span> Download</li>
        <li><span>02</span> Open APK</li>
        <li><span>03</span> Confirm update</li>
      </ol>
    </aside>
    <p className="download-footnote">Free · Local data · No account required</p>
  </section>;
}
