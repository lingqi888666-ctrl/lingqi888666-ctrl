import { test } from 'node:test';
import assert from 'node:assert/strict';
import { localEndTimestamp } from '../src/utils/endDate.js';
test('English date/time input accepts a strict valid local calendar value', () => {
  assert.equal(localEndTimestamp('2028-02-29T18:00'), new Date('2028-02-29T18:00').getTime());
  for (const value of ['2026-02-29T18:00', '2026-04-31T18:00', '2026-13-01T18:00', '2026-10-22T25:00', '2026-10-22T18:60', '10/22/2026', '', '2026-10-22T']) assert.ok(Number.isNaN(localEndTimestamp(value)), value);
});
