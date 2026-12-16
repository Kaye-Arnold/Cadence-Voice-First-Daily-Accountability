'use client';
import { useEffect, useState } from 'react';
import { selectRelease, parseSidecar, type ReleasePayload, type ReleaseAsset } from '../lib/release.mjs';

const API = '/api/releases/latest';
const LATEST_RELEASE = 'https://github.com/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability/releases/latest';

async function boundedFetch(url: string, parent: AbortSignal, headers?: HeadersInit): Promise<Response> {
  const controller = new AbortController();
  const abort = () => controller.abort();
  parent.addEventListener('abort', abort, { once: true });
  if (parent.aborted) abort();
  const timer = setTimeout(abort, 8000);
  try { return await fetch(url, { headers, cache: 'no-store', signal: controller.signal }); }
  finally { clearTimeout(timer); parent.removeEventListener('abort', abort); }
}

function formatBytes(bytes: number) {
  return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
}

function formatReleaseDate(value?: string | null) {
  if (!value) return 'Date unavailable';
  const date = new Date(value);
  return Number.isNaN(date.getTime()) ? 'Date unavailable' : date.toLocaleDateString(undefined, { year: 'numeric', month: 'short', day: 'numeric' });
}

function ReleaseNotesBody({ body }: { body: string }) {
  const lines = body.trim().split(/\r?\n/);
  return <div className="release-notes__body">
    {lines.map((line, index) => {
      const heading = /^(#{1,3})\s+(.+)$/.exec(line.trim());
      const bullet = /^(?:[-*]|\d+\.)\s+(.+)$/.exec(line.trim());
      if (heading) return <h4 key={index}>{heading[2]}</h4>;
      if (bullet) return <p className="release-notes__bullet" key={index}><span aria-hidden="true">•</span>{bullet[1]}</p>;
      if (!line.trim()) return <div className="release-notes__space" key={index} aria-hidden="true" />;
      return <p key={index}>{line}</p>;
    })}
  </div>;
}

export function ReleaseDownload() {
  const [state, setState] = useState<{ release: ReleasePayload; apk: ReleaseAsset; sha: string | null } | null>(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);
  const [attempt, setAttempt] = useState(0);

  useEffect(() => {
    const controller = new AbortController();
    async function load() {
      setLoading(true);
      setError('');
      setState(null);
      try {
        const response = await boundedFetch(API, controller.signal, { Accept: 'application/json' });
        if (!response.ok) throw new Error('The latest release could not be loaded.');
        const data: unknown = await response.json();
        const { release, apk, sha: digest, sidecarUrl } = selectRelease(data);
        let sha = digest;
        if (!sha && sidecarUrl) {
          try {
            const checksumResponse = await boundedFetch(sidecarUrl, controller.signal);
            if (checksumResponse.ok) sha = parseSidecar(await checksumResponse.text());
          } catch { /* If the sidecar is unavailable, keep the APK link and explain the fallback. */ }
        }
        if (!controller.signal.aborted) setState({ release, apk, sha });
      } catch (reason) {
        if (!controller.signal.aborted) setError(reason instanceof Error && reason.name !== 'AbortError' ? reason.message : 'The latest release request timed out or could not be loaded.');
      } finally {
        if (!controller.signal.aborted) setLoading(false);
      }
    }
    void load();
    return () => controller.abort();
  }, [attempt]);

  return <section className="download-panel" id="download" aria-labelledby="download-title">
    <div className="download-panel__topline"><span className="status-dot" aria-hidden="true" />LATEST ANDROID RELEASE</div>
    <h2 id="download-title">Get Cadence.</h2>
    {loading ? <p className="download-meta" role="status">Checking the latest release…</p> : state ? <>
      <div className="release-facts">
        <div><span>VERSION</span><strong>{state.release.tag_name}</strong></div>
        <div><span>RELEASED</span><strong>{formatReleaseDate(state.release.published_at)}</strong></div>
        <div><span>APK SIZE</span><strong>{formatBytes(state.apk.size)}</strong></div>
      </div>
      <p className="release-requirement">Android 12 or newer <span aria-hidden="true">·</span> Offline-first <span aria-hidden="true">·</span> No account</p>
      <a className="button button--primary button--full" href={state.apk.browser_download_url}>Download latest APK <span aria-hidden="true">↓</span></a>
      <p className="checksum"><strong>SHA-256</strong><br />{state.sha ? <code>{state.sha}</code> : 'Checksum unavailable. Use the release page to check the checksum file.'}</p>
      <p className="download-meta">Compare the downloaded file’s SHA-256 with the release checksum. This page does not verify the APK bytes for you.</p>
      {!state.sha && <button className="retry-button" type="button" onClick={() => setAttempt(n => n + 1)}>Retry checksum</button>}
      <details className="release-notes">
        <summary>Release notes <span>{state.release.tag_name}</span></summary>
        {state.release.body?.trim()
          ? <ReleaseNotesBody body={state.release.body} />
          : <p className="download-meta">No notes were supplied for this release.</p>}
        <a className="text-link" href={state.release.html_url} target="_blank" rel="noreferrer">Full release page and checksum ↗</a>
      </details>
    </> : <>
      <p className="download-meta" role="status">{error}</p>
      <button className="button button--primary button--full" type="button" onClick={() => setAttempt(n => n + 1)}>Retry</button>
      <a className="text-link" href={LATEST_RELEASE} target="_blank" rel="noreferrer">Open latest release on GitHub ↗</a>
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
