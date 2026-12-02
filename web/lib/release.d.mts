export type ReleaseAsset = { name: string; size: number; browser_download_url: string; digest?: string | null };
export type ReleasePayload = { tag_name: string; html_url: string; assets: ReleaseAsset[] };
export const APK_NAME: string;
export function selectRelease(data: unknown): { release: ReleasePayload; apk: ReleaseAsset; sha: string | null; sidecarUrl: string | null };
export function parseSidecar(text: string): string | null;
