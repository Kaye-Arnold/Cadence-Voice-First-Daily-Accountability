export type ReleaseAsset = { name: string; size: number; browser_download_url: string; digest?: string | null };
export type ReleasePayload = {
  tag_name: string;
  name?: string | null;
  html_url: string;
  body?: string | null;
  published_at?: string | null;
  draft?: boolean;
  prerelease?: boolean;
  assets: ReleaseAsset[];
};
export const APK_NAME: string;
export function selectRelease(data: unknown): { release: ReleasePayload; apk: ReleaseAsset; sha: string | null; sidecarUrl: string | null };
export function parseSidecar(text: string): string | null;
