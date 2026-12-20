import { describe, expect, it, vi } from 'vitest';
import { jsonResponse } from '@/test/factories';
import { ApiError, getJson, isAbortError } from './http';

describe('getJson', () => {
  it('returns the parsed body for a 2xx response', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(jsonResponse({ ok: true })));

    await expect(getJson('/api/x')).resolves.toEqual({ ok: true });
    expect(fetch).toHaveBeenCalledWith('/api/x', expect.objectContaining({ method: 'GET' }));
  });

  it('turns problem-detail field errors into a readable ApiError', async () => {
    const problem = { status: 400, errors: [{ field: 'size', message: 'must be between 1 and 100' }] };
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(jsonResponse(problem, 400, 'application/problem+json')));

    const error = await getJson('/api/x').catch((e: unknown) => e);

    expect(error).toBeInstanceOf(ApiError);
    expect(error).toMatchObject({ status: 400, message: 'size must be between 1 and 100', problem });
  });

  it('uses the problem detail when there are no field errors', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue(jsonResponse({ status: 500, detail: 'An unexpected error occurred.' }, 500)),
    );

    await expect(getJson('/api/x')).rejects.toThrow('An unexpected error occurred.');
  });

  it('falls back to a generic message when the error body is not JSON', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(new Response('Bad gateway', { status: 502 })));

    await expect(getJson('/api/x')).rejects.toThrow('Request failed (HTTP 502).');
  });
});

describe('isAbortError', () => {
  it('recognizes abort errors only', () => {
    expect(isAbortError(new DOMException('aborted', 'AbortError'))).toBe(true);
    expect(isAbortError(new Error('boom'))).toBe(false);
  });
});
