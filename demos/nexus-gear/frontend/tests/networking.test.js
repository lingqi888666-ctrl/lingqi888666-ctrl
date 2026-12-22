import { test } from 'node:test';
import assert from 'node:assert/strict';
import { loginRedirect, safeReturnPath } from '../src/utils/navigation.js';
import { validateItem, itemPayload } from '../src/utils/validation.js';

test('protected navigation retains the intended internal destination', () => {
  const target = { meta: { requiresAuth: true }, fullPath: '/sell' };
  assert.deepEqual(loginRedirect(target, false), { path: '/login', query: { redirect: '/sell' } });
  assert.equal(loginRedirect(target, true), undefined);
  assert.equal(loginRedirect({ meta: {}, fullPath: '/item/12' }, false), undefined);
});
test('login return paths cannot redirect to external or unknown destinations', () => {
  for (const value of ['https://evil.example', '//evil.example', '/\\evil.example', '/register', ['/sell'], null]) {
    assert.equal(safeReturnPath(value), '/account');
  }
  for (const value of ['/account', '/sell', '/item/12', '/sell?from=account']) assert.equal(safeReturnPath(value), value);
});
test('auction validation produces the four Swagger fields with integer values', () => {
  const form = { name: 'Survey drone', description: 'Clean sensor', starting_bid: '0', end_date: '2099-12-31T12:30' };
  assert.deepEqual(validateItem(form), {});
  assert.deepEqual(Object.keys(itemPayload(form)), ['name', 'description', 'starting_bid', 'end_date']);
  assert.equal(itemPayload(form).starting_bid, 0);
  assert.equal(Number.isSafeInteger(itemPayload(form).end_date), true);
  for (const amount of ['', ' ', '-1', '1.5', 'Infinity', '9007199254740992']) {
    assert.ok(validateItem({ ...form, starting_bid: amount }).starting_bid);
  }
  assert.ok(validateItem({ ...form, end_date: '2000-01-01T12:30' }).end_date);
  assert.ok(validateItem({ ...form, end_date: '' }).end_date);
});
