import { test } from 'node:test';
import assert from 'node:assert/strict';
import { validateAuth, validateBid, validateMessage } from '../src/utils/validation.js';

test('registration and login follow different password requirements', () => {
  const user = { first_name: 'Ada', last_name: 'Lovelace', email: 'ada@example.com', password: 'Secure12!' };
  assert.deepEqual(validateAuth(user, true), {});
  assert.deepEqual(validateAuth({ email: user.email, password: 'legacy' }), {});
  assert.ok(validateAuth({ ...user, password: 'legacy' }, true).password);
});
test('empty and whitespace values have actionable field errors', () => {
  const errors = validateAuth({ first_name: '  ', last_name: '', email: '', password: '' }, true);
  assert.deepEqual(Object.keys(errors), ['first_name', 'last_name', 'email', 'password']);
});
test('registration catches missing strength, invalid email and length boundaries', () => {
  const user = { first_name: 'Ada', last_name: 'Lovelace', email: 'ada@example.com', password: 'Secure12!' };
  for (const password of ['shorT1!', 'secure12!', 'SECURE12!', 'Secure!!!', 'Secure123', 'Secure1!' + 'a'.repeat(24)]) {
    assert.ok(validateAuth({ ...user, password }, true).password);
  }
  assert.ok(validateAuth({ ...user, email: 'bad@@example.com' }, true).email);
  assert.deepEqual(validateAuth({ ...user, password: 'Secure1!' }, true), {});
  assert.deepEqual(validateAuth({ ...user, password: 'Secure1!' + 'a'.repeat(22) }, true), {});
});

test('bid validation rejects empty, fractional, unsafe and non-increasing amounts', () => {
  for (const value of ['', ' ', null, undefined, '-1', '50', '49', '50.5', 'NaN', 'Infinity', '9007199254740992']) {
    assert.ok(validateBid(value, 50), String(value));
  }
  assert.equal(validateBid('51', 50), '');
  assert.equal(validateBid('1', 0), '');
  assert.equal(validateBid(String(Number.MAX_SAFE_INTEGER), Number.MAX_SAFE_INTEGER - 1), '');
  assert.ok(validateBid(String(Number.MAX_SAFE_INTEGER), Number.MAX_SAFE_INTEGER));
});

test('questions and answers require non-whitespace text and retain original content', () => {
  for (const value of ['', ' \n ', null, undefined, 12]) assert.ok(validateMessage(value, 'a question'));
  assert.equal(validateMessage('Does the compass work?', 'a question'), '');
  assert.equal(validateMessage('  Yes.\nCalibrated.  ', 'an answer'), '');
});
