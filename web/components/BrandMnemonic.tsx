'use client';

import { useEffect, useRef, useState } from 'react';

export const MNEMONIC_VIDEO_URL =
  'https://res.cloudinary.com/bjjgeohk/video/upload/v1797394517/cadence_brand_mnemonic_djwol7.mp4';

export function BrandMnemonic() {
  const containerRef = useRef<HTMLDivElement | null>(null);
  const videoRef = useRef<HTMLVideoElement | null>(null);

  const [shouldLoad, setShouldLoad] = useState(false);
  const [inView, setInView] = useState(false);
  const [userPaused, setUserPaused] = useState(false);
  const [isPlaying, setIsPlaying] = useState(false);
  const [isMuted, setIsMuted] = useState(true);
  const [reducedMotion, setReducedMotion] = useState(false);
  const [hasError, setHasError] = useState(false);

  // Detect OS reduced-motion preference once on mount.
  useEffect(() => {
    const mq = window.matchMedia('(prefers-reduced-motion: reduce)');
    const sync = () => setReducedMotion(mq.matches);
    sync();
    mq.addEventListener('change', sync);
    return () => mq.removeEventListener('change', sync);
  }, []);

  // Lazy-mount near the viewport and pause automatically when scrolled off-screen.
  useEffect(() => {
    const node = containerRef.current;
    if (!node || typeof IntersectionObserver === 'undefined') {
      setShouldLoad(true);
      setInView(true);
      return;
    }

    const loadObserver = new IntersectionObserver(
      (entries) => {
        if (entries.some((entry) => entry.isIntersecting)) {
          setShouldLoad(true);
          loadObserver.disconnect();
        }
      },
      { rootMargin: '180px 0px' },
    );

    const visibilityObserver = new IntersectionObserver(
      (entries) => {
        const visible = entries.some((entry) => entry.isIntersecting);
        setInView(visible);
      },
      { threshold: 0.25 },
    );

    loadObserver.observe(node);
    visibilityObserver.observe(node);

    return () => {
      loadObserver.disconnect();
      visibilityObserver.disconnect();
    };
  }, []);

  // Autoplay loop while visible (unless user paused or prefers reduced motion); pause when hidden.
  useEffect(() => {
    const video = videoRef.current;
    if (!video || !shouldLoad || hasError) return;

    function syncPlayback() {
      const el = videoRef.current;
      if (!el) return;
      const pageVisible = document.visibilityState === 'visible';
      if (inView && pageVisible && !userPaused && !reducedMotion) {
        const playPromise = el.play();
        if (playPromise) {
          playPromise.catch(() => {
            setIsPlaying(false);
          });
        }
      } else {
        el.pause();
      }
    }

    syncPlayback();
    document.addEventListener('visibilitychange', syncPlayback);
    return () => document.removeEventListener('visibilitychange', syncPlayback);
  }, [shouldLoad, inView, userPaused, reducedMotion, hasError]);

  function togglePlay() {
    const video = videoRef.current;
    if (!video) return;
    if (video.paused) {
      setUserPaused(false);
      setReducedMotion(false);
      video.play().catch(() => setIsPlaying(false));
    } else {
      setUserPaused(true);
      video.pause();
    }
  }

  function toggleMute() {
    const video = videoRef.current;
    if (!video) return;
    const nextMuted = !isMuted;
    video.muted = nextMuted;
    setIsMuted(nextMuted);
    if (!nextMuted && video.paused) {
      setUserPaused(false);
      setReducedMotion(false);
      video.play().catch(() => setIsPlaying(false));
    }
  }

  function retryStream() {
    setHasError(false);
    setUserPaused(false);
    setShouldLoad(true);
    const video = videoRef.current;
    if (video) {
      video.load();
      video.play().catch(() => setIsPlaying(false));
    }
  }

  return (
    <div className="mnemonic-card" ref={containerRef}>
      <div className="mnemonic-player">
        <div className="mnemonic-player__bar">
          <div className="mnemonic-player__title">
            <span className="eyebrow">AUDIO-VISUAL SIGNATURE</span>
            <h3>CADENCE BRAND MNEMONIC.</h3>
          </div>

          <div className="mnemonic-player__controls">
            {!hasError && (
              <>
                <button
                  type="button"
                  className="mnemonic-pill"
                  onClick={togglePlay}
                  aria-pressed={isPlaying}
                >
                  {isPlaying ? 'Pause' : 'Play'}
                </button>
                <button
                  type="button"
                  className="mnemonic-pill"
                  onClick={toggleMute}
                  aria-pressed={!isMuted}
                >
                  {isMuted ? 'Unmute' : 'Mute'}
                </button>
              </>
            )}
            <a
              className="text-link"
              href={MNEMONIC_VIDEO_URL}
              target="_blank"
              rel="noreferrer"
            >
              Direct MP4 ↗
            </a>
          </div>
        </div>

        {hasError ? (
          <div className="mnemonic-error" role="alert">
            <p>Could not stream the brand mnemonic right now. Check your connection or open the MP4 directly.</p>
            <div className="mnemonic-actions">
              <button type="button" className="retry-button" onClick={retryStream}>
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
          <div className="mnemonic-stage">
            {shouldLoad ? (
              <video
                ref={videoRef}
                className="mnemonic-video"
                autoPlay={!reducedMotion}
                loop
                muted={isMuted}
                playsInline
                preload="metadata"
                aria-label="Cadence brand mnemonic video"
                onPlay={() => setIsPlaying(true)}
                onPause={() => setIsPlaying(false)}
                onError={() => setHasError(true)}
                onClick={togglePlay}
              >
                <source src={MNEMONIC_VIDEO_URL} type="video/mp4" />
                Your browser cannot play inline MP4 video.{' '}
                <a href={MNEMONIC_VIDEO_URL} target="_blank" rel="noreferrer">
                  Open the Cadence brand mnemonic directly
                </a>
                .
              </video>
            ) : (
              <div className="mnemonic-placeholder" aria-hidden="true">
                <div className="mnemonic-bars">
                  <span />
                  <span />
                  <span />
                  <span />
                  <span />
                </div>
              </div>
            )}
          </div>
        )}

        <p className="mnemonic-caption">
          Muted autoplay loop while visible · Pauses automatically off-screen to save battery and memory.
        </p>
      </div>
    </div>
  );
}
