import { test } from 'node:test';
import assert from 'node:assert/strict';
import { draftsKey, createDraftStore, parseDrafts, draftForm } from '../src/utils/drafts.js';

function fixture() {
  const data = new Map([['aerobid-session', 'session'], ['nexus-gear-watchlist:v1', '[4]']]);
  const storage = { getItem: key => data.get(key) ?? null, setItem: (key, value) => data.set(key, value) };
  let id = 0;
  return { data, storage, store: createDraftStore(() => storage, () => 'draft-' + ++id, () => 123456) };
}
test('incomplete drafts save, survive store reload, edit and delete without touching auth/watchlist', () => {
  const { data, storage, store } = fixture();
  const first = store.save({ name: 'Keyboard', category_ids: [8, 2] });
  assert.deepEqual(first.form, { name: 'Keyboard', description: '', starting_bid: '', end_date: '', category_ids: [8, 2], image_data: '' });
  const reload = createDraftStore(() => storage);
  assert.deepEqual(reload.list(), [first]);
  const second = reload.save({ ...first.form, description: 'Revised' }, first.id, first.revision);
  assert.equal(second.revision, 2); assert.equal(reload.list()[0].form.description, 'Revised');
  reload.remove(second.id, second.revision); assert.deepEqual(reload.list(), []);
  assert.equal(data.get('aerobid-session'), 'session'); assert.equal(data.get('nexus-gear-watchlist:v1'), '[4]');
});
test('stale editors cannot overwrite or delete a draft changed in another tab', () => {
  const { store, storage } = fixture(); const original = store.save({ name: 'Original' });
  const other = createDraftStore(() => storage);
  other.save({ name: 'New version' }, original.id, original.revision);
  assert.throws(() => store.save({ name: 'Stale' }, original.id, original.revision), /changed in another tab/);
  assert.throws(() => store.remove(original.id, original.revision), /changed in another tab/);
  assert.equal(store.list()[0].form.name, 'New version');
});
test('removed drafts do not reappear from a stale save', () => {
  const { store } = fixture(); const draft = store.save({}); store.remove(draft.id, draft.revision);
  assert.throws(() => store.save({}, draft.id, draft.revision), /removed in another tab/);
  assert.deepEqual(store.list(), []);
});
test('corrupt or unsupported storage is preserved instead of silently overwritten', () => {
  const { data, store } = fixture();
  for (const value of ['bad json', '{}', '[null]', '[{"id":"bad"}]']) {
    data.set(draftsKey, value); assert.throws(() => store.list(), /Saved draft/);
    assert.throws(() => store.save({}), /Saved draft/); assert.equal(data.get(draftsKey), value);
  }
});
test('blocked and full storage report failure; no success result is returned', () => {
  assert.throws(() => createDraftStore(() => { throw new Error('blocked'); }).save({}), /unavailable/);
  const { store, storage } = fixture(); storage.setItem = () => { throw new Error('quota'); };
  assert.throws(() => store.save({}), /Could not save/); assert.deepEqual(store.list(), []);
});
test('draft capacity does not evict another saved listing; existing drafts remain editable', () => {
  const { store } = fixture(); for (let i = 0; i < 100; i++) store.save({ name: 'Draft ' + i });
  assert.throws(() => store.save({}), /100 drafts/); const first = store.list()[0];
  store.save({ name: 'Edited at capacity' }, first.id, first.revision); assert.equal(store.list().length, 100);
});
test('stored drafts retain create-form fields and treat markup as plain text', () => {
  assert.equal(draftForm({ starting_bid: 50 }).starting_bid, '50');
  assert.equal(draftForm({ name: '<script>alert(1)</script>' }).name, '<script>alert(1)</script>');
  assert.deepEqual(draftForm({ category_ids: [2, 2, '3', -1], token: 'private' }).category_ids, [2]);
  assert.equal('token' in draftForm({ token: 'private' }), false); assert.deepEqual(parseDrafts(null), []);
});
