import { resolveImageUrl } from './image-url.util';

describe('resolveImageUrl', () => {
  it('prefixes relative /api image paths with the gateway origin in dev', () => {
    expect(resolveImageUrl('/api/products/images/abc.png', 'http://localhost:8080/api'))
      .toBe('http://localhost:8080/api/products/images/abc.png');
  });

  it('keeps relative /api paths intact in production proxy mode', () => {
    expect(resolveImageUrl('/api/products/images/abc.png', '/api'))
      .toBe('/api/products/images/abc.png');
  });

  it('leaves absolute http, https, blob, and data URLs unchanged', () => {
    expect(resolveImageUrl('https://images.unsplash.com/photo-1', 'http://localhost:8080/api'))
      .toBe('https://images.unsplash.com/photo-1');
    expect(resolveImageUrl('http://cdn.example.com/a.jpg', 'http://localhost:8080/api'))
      .toBe('http://cdn.example.com/a.jpg');
    expect(resolveImageUrl('blob:http://localhost:4200/123', 'http://localhost:8080/api'))
      .toBe('blob:http://localhost:4200/123');
    expect(resolveImageUrl('data:image/png;base64,abc', 'http://localhost:8080/api'))
      .toBe('data:image/png;base64,abc');
  });

  it('returns empty string for null, undefined, or blank values', () => {
    expect(resolveImageUrl(null, 'http://localhost:8080/api')).toBe('');
    expect(resolveImageUrl(undefined, 'http://localhost:8080/api')).toBe('');
    expect(resolveImageUrl('   ', 'http://localhost:8080/api')).toBe('');
  });
});
