/**
 * Validates that a post-login returnUrl is strictly a safe, same-origin relative path.
 * Blocks absolute URLs, protocol-relative URLs (//), backslashes (\), control characters,
 * and URL-encoded bypass attempts (%2f, %5c, etc.).
 */
export function sanitizeReturnUrl(rawUrl: string | null | undefined, fallback = '/'): string {
  if (!rawUrl || typeof rawUrl !== 'string') {
    return fallback;
  }

  const trimmed = rawUrl.trim();
  if (!trimmed.startsWith('/')) {
    return fallback;
  }

  // Reject protocol-relative paths, backslashes, and whitespace/control characters
  if (trimmed.startsWith('//') || trimmed.includes('\\') || /[\u0000-\u001F\u007F]/.test(trimmed)) {
    return fallback;
  }

  // Check decoded form as well to block encoded slash/backslash/protocol bypasses
  try {
    const decoded = decodeURIComponent(trimmed);
    if (
      !decoded.startsWith('/') ||
      decoded.startsWith('//') ||
      decoded.includes('\\') ||
      decoded.includes('://') ||
      /[\u0000-\u001F\u007F]/.test(decoded)
    ) {
      return fallback;
    }
    // Reject double-encoded bypasses (e.g. %252f -> %2f -> /)
    const doubleDecoded = decodeURIComponent(decoded);
    if (doubleDecoded.startsWith('//') || doubleDecoded.includes('\\') || doubleDecoded.includes('://')) {
      return fallback;
    }
  } catch {
    return fallback;
  }

  // Final origin check using URL parser against a fixed dummy origin
  try {
    const base = 'https://app.local';
    const resolved = new URL(trimmed, base);
    if (resolved.origin !== base) {
      return fallback;
    }
    return `${resolved.pathname}${resolved.search}${resolved.hash}`;
  } catch {
    return fallback;
  }
}
