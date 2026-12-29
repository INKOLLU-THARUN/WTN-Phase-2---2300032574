import { getTokenExpirationMs, isTokenExpired, parseJwtPayload } from './jwt.util';

export function buildFakeJwt(expEpochSeconds: number, extraClaims: Record<string, unknown> = {}): string {
  const header = btoa(JSON.stringify({ alg: 'HS256', typ: 'JWT' }))
    .replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
  const payload = btoa(JSON.stringify({ sub: '42', exp: expEpochSeconds, ...extraClaims }))
    .replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
  return `${header}.${payload}.signature`;
}

describe('jwt.util', () => {
  it('parses valid JWT payload', () => {
    const exp = Math.floor(Date.now() / 1000) + 3600;
    const token = buildFakeJwt(exp, { role: 'FARMER' });
    expect(parseJwtPayload(token)?.['role']).toBe('FARMER');
    expect(getTokenExpirationMs(token)).toBe(exp * 1000);
    expect(isTokenExpired(token)).toBeFalse();
  });

  it('treats expired and near-expiry tokens as expired', () => {
    const past = Math.floor(Date.now() / 1000) - 60;
    const soon = Math.floor(Date.now() / 1000) + 5;
    expect(isTokenExpired(buildFakeJwt(past))).toBeTrue();
    expect(isTokenExpired(buildFakeJwt(soon), 10)).toBeTrue();
  });

  it('treats malformed or missing tokens as expired safely', () => {
    expect(parseJwtPayload(null)).toBeNull();
    expect(parseJwtPayload('not-a-jwt')).toBeNull();
    expect(parseJwtPayload('a.!!!invalid!!!.c')).toBeNull();
    expect(isTokenExpired('not-a-jwt')).toBeTrue();
  });
});
