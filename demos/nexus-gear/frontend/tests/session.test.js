import { test } from 'node:test';
import assert from 'node:assert/strict';

const storage = new Map();
const session = { user_id: 7, session_token: 'a'.repeat(64) };
storage.set('aerobid-session', JSON.stringify(session));
globalThis.localStorage = {
  getItem: key => storage.get(key) ?? null,
  setItem: (key, value) => storage.set(key, value),
  removeItem: key => storage.delete(key)
};
let listener;
globalThis.window = { localStorage, addEventListener: (event, callback) => { if (event === 'storage') listener = callback; } };
const { auth, parseSession } = await import('../src/services/session.js');

test('a saved localStorage login is restored on module initialization', () => {
  assert.deepEqual(auth.session, session);
  assert.equal(auth.isAuthenticated, true);
});
test('malformed stored sessions never authenticate', () => {
  for (const raw of ['bad JSON', 'null', '{}', JSON.stringify({ ...session, user_id: 0 }),
    JSON.stringify({ ...session, user_id: '7' }), JSON.stringify({ ...session, session_token: 'bad' })]) {
    assert.equal(parseSession(raw), null);
  }
});
test('save and logout preserve unrelated localStorage data', () => {
  storage.set('aerobid-drafts', '[{"name":"unfinished"}]');
  auth.setSession(session);
  assert.deepEqual(JSON.parse(storage.get('aerobid-session')), session);
  auth.clearSession();
  assert.equal(storage.has('aerobid-session'), false);
  assert.equal(storage.get('aerobid-drafts'), '[{"name":"unfinished"}]');
});
test('another tab login/logout updates memory; unrelated storage does not', () => {
  listener({ storageArea: localStorage, key: 'aerobid-session', newValue: JSON.stringify(session) });
  assert.equal(auth.isAuthenticated, true);
  listener({ storageArea: localStorage, key: 'aerobid-drafts', newValue: null });
  assert.equal(auth.isAuthenticated, true);
  listener({ storageArea: localStorage, key: 'aerobid-session', newValue: null });
  assert.equal(auth.isAuthenticated, false);
  assert.match(auth.notice, /another tab/);
  auth.setSession(session);
  listener({ storageArea: localStorage, key: null, newValue: null });
  assert.equal(auth.isAuthenticated, false);
});
