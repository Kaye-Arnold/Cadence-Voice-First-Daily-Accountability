'use client';
import { useEffect, useState } from 'react';

const REPO = 'https://github.com/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability';
const API = 'https://api.github.com/repos/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability/releases/latest';
type Release = { tag_name: string; assets: { name: string; size: number; browser_download_url: string }[] };

export function Download() {
  const [release, setRelease] = useState<Release | null>(null);
  const [loading, setLoading] = useState(true);
  useEffect(() => {
    const controller = new AbortController();
    fetch(API, { signal: controller.signal, headers: { Accept: 'application/vnd.github+json' } })
      .then(r => { if (!r.ok) throw new Error('No release'); return r.json(); })
      .then((data: Release) => setRelease(data))
      .catch(() => {})
      .finally(() => { if (!controller.signal.aborted) setLoading(false); });
    return () => controller.abort();
  }, []);
  const apk = release?.assets?.find(a => a.name === 'cadence-android-latest.apk') ?? release?.assets?.find(a => a.name.endsWith('.apk'));
  return <div className="download-wrap">
    {apk ? <a className="button button-primary" href={apk.browser_download_url}>Download for Android <span>↗</span></a> : <a className="button button-primary" href={`${REPO}/releases`}>View releases <span>↗</span></a>}
    <div className="download-meta"><span className="status-dot" />{loading ? 'Checking for the latest release…' : apk ? `${release?.tag_name}  ·  ${(apk.size / 1024 / 1024).toFixed(1)} MB  ·  APK` : 'APK not available yet · Check GitHub releases'}</div>
  </div>;
}

const steps = [
  { n: '01', name: 'Plan', title: 'Give your day a direction.', body: 'Pick one meaningful action and a time to do it. No sprawling to-do lists, just a clear next step.', example: 'Write for 20 minutes', detail: 'TODAY · 9:00 AM', icon: '✳' },
  { n: '02', name: 'Prompt', title: 'A gentle nudge, right on time.', body: 'Cadence reminds you when it’s time to begin. Voice when available; a notification when it isn’t.', example: 'It’s time to begin.', detail: 'YOUR PROMPT IS READY', icon: '◖))' },
  { n: '03', name: 'Act', title: 'Start small. Start now.', body: 'Tap start and give the task your attention. If life gets in the way, snooze for ten minutes.', example: 'You’re doing the thing.', detail: 'IN PROGRESS', icon: '↗' },
  { n: '04', name: 'Report', title: 'Say how it went.', body: 'Capture a quick voice report or type it in. Your words stay right there on your device.', example: 'I showed up today.', detail: 'REPORT SAVED LOCALLY', icon: '≋' },
  { n: '05', name: 'Reflect', title: 'Notice the progress.', body: 'Make space to reflect on what worked. Then carry that momentum into whatever comes next.', example: 'One step is enough.', detail: 'A MOMENT FOR YOU', icon: '✦' },
];
export function Loop() {
  const [selected, setSelected] = useState(0);
  const step = steps[selected];
  return <div className="loop-layout">
    <div><div className="loop-tabs" role="tablist" aria-label="The Cadence loop">{steps.map((s, i) => <button key={s.name} role="tab" aria-selected={i === selected} aria-controls="loop-panel" id={`tab-${i}`} className={i === selected ? 'active' : ''} onClick={() => setSelected(i)}><span>{s.n}</span>{s.name}<b>↗</b></button>)}</div></div>
    <div className="loop-panel" role="tabpanel" id="loop-panel" aria-labelledby={`tab-${selected}`}><div className="panel-top"><span>THE CADENCE LOOP</span><span>{step.n} / 05</span></div><div className="panel-symbol">{step.icon}</div><h3>{step.title}</h3><p>{step.body}</p><div className="panel-example"><span className="tiny-dot"/><div><small>{step.detail}</small><strong>{step.example}</strong></div><span className="example-arrow">↗</span></div></div>
  </div>;
}
