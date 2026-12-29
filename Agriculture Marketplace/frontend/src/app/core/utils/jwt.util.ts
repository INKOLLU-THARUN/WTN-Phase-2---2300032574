export interface JwtPayload {
  exp?: number;
  sub?: string;
  role?: string;
  type?: string;
  [key: string]: unknown;
}

function decodeBase64Url(segment: string): string | null {
  try {
    const normalized = segment.replace(/-/g, '+').replace(/_/g, '/');
    const padLength = (4 - (normalized.length % 4)) % 4;
    const padded = normalized + '='.repeat(padLength);
    return atob(padded);
  } catch {
    return null;
  }
}

export function parseJwtPayload(token: string | null | undefined): JwtPayload | null {
  if (!token || typeof token !== 'string') {
    return null;
  }
  const parts = token.split('.');
  if (parts.length !== 3 || !parts[1]) {
    return null;
  }
  const decoded = decodeBase64Url(parts[1]);
  if (!decoded) {
    return null;
  }
  try {
    const parsed = JSON.parse(decoded);
    return parsed && typeof parsed === 'object' ? (parsed as JwtPayload) : null;
  } catch {
    return null;
  }
}

export function getTokenExpirationMs(token: string | null | undefined): number | null {
  const payload = parseJwtPayload(token);
  if (!payload || typeof payload.exp !== 'number' || !Number.isFinite(payload.exp)) {
    return null;
  }
  return payload.exp * 1000;
}

export function isTokenExpired(token: string | null | undefined, skewSeconds = 10): boolean {
  const expMs = getTokenExpirationMs(token);
  if (expMs === null) {
    return true;
  }
  return expMs <= Date.now() + skewSeconds * 1000;
}
