import { sanitizeReturnUrl } from './return-url.util';

describe('sanitizeReturnUrl', () => {
  it('allows safe same-origin relative paths with query/hash', () => {
    expect(sanitizeReturnUrl('/profile')).toBe('/profile');
    expect(sanitizeReturnUrl('/checkout?step=2#payment')).toBe('/checkout?step=2#payment');
    expect(sanitizeReturnUrl('/dashboard/farmer')).toBe('/dashboard/farmer');
  });

  it('blocks absolute, protocol-relative, backslash, and encoded bypasses', () => {
    expect(sanitizeReturnUrl('https://evil.example/phish', '/')).toBe('/');
    expect(sanitizeReturnUrl('//evil.example', '/')).toBe('/');
    expect(sanitizeReturnUrl('/\\evil.example', '/')).toBe('/');
    expect(sanitizeReturnUrl('/%2f%2fevil.example', '/')).toBe('/');
    expect(sanitizeReturnUrl('/%5cevil.example', '/')).toBe('/');
    expect(sanitizeReturnUrl('/%252f%252fevil.example', '/')).toBe('/');
    expect(sanitizeReturnUrl('javascript:alert(1)', '/')).toBe('/');
    expect(sanitizeReturnUrl('', '/dashboard/customer')).toBe('/dashboard/customer');
  });
});
