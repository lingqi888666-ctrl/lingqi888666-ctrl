import { test } from 'node:test';
import assert from 'node:assert/strict';
import { timeRemaining } from '../src/utils/format.js';

test('countdown shows real long durations instead of wrapping at 24 hours', () => {
  assert.equal(timeRemaining(3 * 86400000 + 7 * 3600000, 0), '3d 07h');
  assert.equal(timeRemaining(86400000, 0), '1d 00h');
  assert.equal(timeRemaining(86399000, 0), '23 : 59 : 59');
});

test('countdown preserves the final second and closes at the actual end', () => {
  assert.equal(timeRemaining(3661000, 0), '01 : 01 : 01');
  assert.equal(timeRemaining(1000, 999), '00 : 00 : 01');
  assert.equal(timeRemaining(1000, 1000), 'Auction ended');
  assert.equal(timeRemaining(1000, 2000), 'Auction ended');
});

test('unavailable time is not displayed as an invented countdown', () => {
  assert.equal(timeRemaining(undefined, 0), 'Time unavailable');
  assert.equal(timeRemaining(Infinity, 0), 'Time unavailable');
  assert.equal(timeRemaining(1000, NaN), 'Time unavailable');
});
