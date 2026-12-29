/**
 * Resolves backend-relative image paths (e.g. "/api/products/images/uuid.png")
 * against the configured API origin so local dev (localhost:4200 -> localhost:8080)
 * and production reverse-proxy ("/api" -> same origin) both load images cleanly.
 */
export function resolveImageUrl(url: string | null | undefined, apiBaseUrl: string): string {
  if (!url) {
    return '';
  }
  const trimmed = url.trim();
  if (!trimmed) {
    return '';
  }
  if (/^(https?:\/\/|blob:|data:)/i.test(trimmed)) {
    return trimmed;
  }
  const normalizedBase = (apiBaseUrl || '').trim().replace(/\/+$/, '');
  if (!/^https?:\/\//i.test(normalizedBase)) {
    return trimmed;
  }
  try {
    const origin = new URL(normalizedBase).origin;
    const normalizedPath = trimmed.startsWith('/') ? trimmed : `/${trimmed}`;
    return `${origin}${normalizedPath}`;
  } catch {
    return trimmed;
  }
}
