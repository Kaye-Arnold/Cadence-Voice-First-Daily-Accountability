'use client';

import { useState } from 'react';

export const MNEMONIC_VIDEO_URL =
  'https://res.cloudinary.com/bjjgeohk/video/upload/v1797394517/cadence_brand_mnemonic_djwol7.mp4';

export function BrandMnemonic() {
  const [isPlaying, setIsPlaying] = useState(false);
  const [hasError, setHasError] = useState(false);

  function startPlayback() {
    setHasError(false);
    setIsPlaying(true);
  }

  function closePlayer() {
    setIsPlaying(false);
    setHasError(false);
  }

  return (
    <div className="mnemonic-card">
      {!isPlaying ? (
        <div className="mnemonic-facade">
          <div className="mnemonic-bars" aria-hidden="true">
            <span />
            <span />
            <span />
            <span />
            <span />
          </div>
          <div className="mnemonic-copy">
            <span className="eyebrow">AUDIO-VISUAL SIGNATURE</span>
            <h3>CADENCE BRAND MNEMONIC.</h3>
            <p>
              Tap to stream the Cadence brand mnemonic on demand. Zero video bytes are downloaded until you press play.
            </p>
          </div>
          <div className="mnemonic-actions">
            <button
              type="button"
              className="button button--primary"
              onClick={startPlayback}
            >
              Play mnemonic <span aria-hidden="true">▶</span>
            </button>
            <a
              className="text-link"
              href={MNEMONIC_VIDEO_URL}
              target="_blank"
              rel="noreferrer"
            >
              Open MP4 directly ↗
            </a>
          </div>
        </div>
      ) : (
        <div className="mnemonic-player">
          <div className="mnemonic-player__bar">
            <span className="eyebrow">CADENCE BRAND MNEMONIC</span>
            <div className="mnemonic-player__controls">
              <a
                className="text-link"
                href={MNEMONIC_VIDEO_URL}
                target="_blank"
                rel="noreferrer"
              >
                Direct MP4 ↗
              </a>
              <button
                type="button"
                className="mnemonic-close"
                onClick={closePlayer}
              >
                Close player
              </button>
            </div>
          </div>

          {hasError ? (
            <div className="mnemonic-error" role="alert">
              <p>Could not stream the video right now. Check your connection or open the MP4 directly.</p>
              <div className="mnemonic-actions">
                <button type="button" className="retry-button" onClick={startPlayback}>
                  Retry playback
                </button>
                <a
                  className="text-link"
                  href={MNEMONIC_VIDEO_URL}
                  target="_blank"
                  rel="noreferrer"
                >
                  Open MP4 directly ↗
                </a>
              </div>
            </div>
          ) : (
            <video
              className="mnemonic-video"
              controls
              autoPlay
              playsInline
              preload="metadata"
              onError={() => setHasError(true)}
            >
              <source src={MNEMONIC_VIDEO_URL} type="video/mp4" />
              Your browser cannot play inline MP4 video.{' '}
              <a href={MNEMONIC_VIDEO_URL} target="_blank" rel="noreferrer">
                Open the Cadence brand mnemonic directly
              </a>
              .
            </video>
          )}
        </div>
      )}
    </div>
  );
}
