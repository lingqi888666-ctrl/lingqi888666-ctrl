import { test } from 'node:test';
import assert from 'node:assert/strict';

const storage = new Map();
globalThis.localStorage = {
  getItem: key => storage.get(key) ?? null,
  setItem: (key, value) => storage.set(key, value),
  removeItem: key => storage.delete(key)
};
const { auth } = await import('../src/services/session.js');
const { request, ApiError } = await import('../src/services/api.js');

test('authenticated requests send the token and parse JSON', async t => {
  auth.setSession({ user_id: 42, session_token: 'a'.repeat(64) });
  t.mock.method(globalThis, 'fetch', async (url, options) => {
    assert.equal(url, '/api/logout');
    assert.equal(options.headers['X-Authorization'], 'a'.repeat(64));
    assert.equal(options.method, 'POST');
    return Response.json({ ok: true });
  });
  assert.deepEqual(await request('/logout', { method: 'POST', authenticated: true }), { ok: true });
});
test('public requests omit token; text success responses are supported', async t => {
  t.mock.method(globalThis, 'fetch', async (_, options) => {
    assert.equal(options.headers['X-Authorization'], undefined);
    return new Response('OK', { headers: { 'Content-Type': 'text/plain' } });
  });
  assert.equal(await request('/users/42'), null);
});
test('invalid sessions are removed from memory and browser storage', async t => {
  auth.setSession({ user_id: 42, session_token: 'b'.repeat(64) });
  t.mock.method(globalThis, 'fetch', async () => new Response('Unauthorized', { status: 401 }));
  await assert.rejects(request('/logout', { method: 'POST', authenticated: true }), error => error instanceof ApiError && error.status === 401);
  assert.equal(auth.session, null);
  assert.equal(storage.get('aerobid-session'), undefined);
  assert.match(auth.notice, /sign in again/);
});
test('validation errors preserve server messages and valid sessions', async t => {
  auth.setSession({ user_id: 42, session_token: 'c'.repeat(64) });
  t.mock.method(globalThis, 'fetch', async () => Response.json({ error_message: 'Email already registered.' }, { status: 400 }));
  await assert.rejects(request('/users', { method: 'POST', body: {} }), /Email already registered/);
  assert.equal(auth.session.user_id, 42);
});
test('network and timeout errors give actionable feedback', async t => {
  t.mock.method(globalThis, 'fetch', async () => { throw new TypeError('Failed to fetch'); });
  await assert.rejects(request('/users/42'), /Unable to connect/);
  t.mock.method(globalThis, 'fetch', async () => { throw new DOMException('Aborted', 'AbortError'); });
  await assert.rejects(request('/users/42'), /timed out/);
});
test('malformed JSON and server failure cannot become success', async t => {
  t.mock.method(globalThis, 'fetch', async () => new Response('{invalid', { headers: { 'Content-Type': 'application/json' } }));
  await assert.rejects(request('/users/42'), /unreadable response/);
  t.mock.method(globalThis, 'fetch', async () => new Response('Error details', { status: 500 }));
  await assert.rejects(request('/users/42'), /service is unavailable/);
});
test('unavailable browser storage leaves a usable in-memory session with feedback', t => {
  t.mock.method(globalThis.localStorage, 'setItem', () => { throw new Error('storage blocked'); });
  auth.setSession({ user_id: 42, session_token: 'd'.repeat(64) });
  assert.equal(auth.isAuthenticated, true);
  assert.match(auth.storageWarning, /storage is unavailable/);
});

test('unauthenticated protected calls fail before sending a request', async t => {
  auth.clearSession();
  const fetch = t.mock.method(globalThis, 'fetch', async () => { throw new Error('must not fetch'); });
  await assert.rejects(request('/item', { method: 'POST', authenticated: true }), error => error.status === 401);
  assert.equal(fetch.mock.callCount(), 0);
});

test('a delayed unauthorized response cannot clear a newer login', async t => {
  auth.setSession({ user_id: 42, session_token: 'e'.repeat(64) });
  t.mock.method(globalThis, 'fetch', async () => {
    auth.setSession({ user_id: 43, session_token: 'f'.repeat(64) });
    return new Response('Unauthorized', { status: 401 });
  });
  await assert.rejects(request('/logout', { method: 'POST', authenticated: true }), error => error.status === 401);
  assert.equal(auth.session.user_id, 43);
});
