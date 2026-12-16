import { NextResponse } from 'next/server';

// Refresh the public release metadata once per minute. GitHub's /latest endpoint
// excludes drafts and prereleases, so the portal never lists historical builds.
export const revalidate = 60;

const GITHUB_LATEST = 'https://api.github.com/repos/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability/releases/latest';
const CACHE_HEADERS = {
  'Cache-Control': 'public, max-age=0, s-maxage=60, stale-while-revalidate=60',
};

export async function GET() {
  try {
    const upstream = await fetch(GITHUB_LATEST, {
      headers: {
        Accept: 'application/vnd.github+json',
        'X-GitHub-Api-Version': '2022-11-28',
      },
      next: { revalidate: 60 },
    });

    if (!upstream.ok) {
      console.error(`GitHub latest release API returned ${upstream.status}.`);
      return NextResponse.json(
        { error: 'The latest Cadence release is temporarily unavailable.' },
        { status: 502, headers: { 'Cache-Control': 'no-store' } }
      );
    }

    const release: unknown = await upstream.json();
    if (!release || typeof release !== 'object' || Array.isArray(release)) {
      return NextResponse.json(
        { error: 'The latest Cadence release metadata was invalid.' },
        { status: 502, headers: { 'Cache-Control': 'no-store' } }
      );
    }

    const value = release as Record<string, unknown>;
    if (value.draft === true || value.prerelease === true || !Array.isArray(value.assets)) {
      return NextResponse.json(
        { error: 'The latest stable Cadence release is not available yet.' },
        { status: 404, headers: { 'Cache-Control': 'no-store' } }
      );
    }

    const payload = {
      tag_name: value.tag_name,
      name: value.name,
      html_url: value.html_url,
      body: value.body,
      published_at: value.published_at,
      draft: value.draft,
      prerelease: value.prerelease,
      assets: value.assets.map((asset: unknown) => {
        if (!asset || typeof asset !== 'object' || Array.isArray(asset)) return asset;
        const item = asset as Record<string, unknown>;
        return {
          name: item.name,
          size: item.size,
          browser_download_url: item.browser_download_url,
          digest: item.digest,
        };
      }),
    };

    return NextResponse.json(payload, { headers: CACHE_HEADERS });
  } catch (error) {
    console.error('Could not fetch latest release metadata.', error);
    return NextResponse.json(
      { error: 'The latest Cadence release is temporarily unavailable.' },
      { status: 502, headers: { 'Cache-Control': 'no-store' } }
    );
  }
}
