import { test } from 'node:test';
import assert from 'node:assert/strict';
import { featuredLots, closingLots } from '../src/utils/marketplace.js';
import { parseSavedLots, toggleSavedLot } from '../src/utils/savedLots.js';
import { createLotReader } from '../src/services/lotSummary.js';

test('featured selection uses live actual lots and falls back without inventing products', () => {
  const gpu = { item_id: 3, name: 'NVIDIA GeForce RTX 5090 Founders Edition', end_date: 20 };
  const other = { item_id: 4, name: 'Seller custom PC', end_date: 40 };
  assert.deepEqual(featuredLots([other, gpu], 10), [gpu]);
  assert.deepEqual(featuredLots([other, gpu], 20), [other]);
  assert.deepEqual(featuredLots([other, gpu], 40), []);
});
test('ending soon excludes expired and distant lots, sorts and leaves input unchanged', () => {
  const lots = [{ item_id: 1, end_date: 86400001 }, { item_id: 2, end_date: 0 }, { item_id: 3, end_date: 86400000 }, { item_id: 4, end_date: 100 }];
  assert.deepEqual(closingLots(lots, 0).map(lot => lot.item_id), [4, 3]);
  assert.deepEqual(closingLots(lots, 0, Infinity).map(lot => lot.item_id), [4, 3, 1]);
  assert.equal(lots[0].item_id, 1);
});
test('saved lots reject malformed data and toggle only valid IDs', () => {
  assert.deepEqual(parseSavedLots('{broken'), []);
  assert.deepEqual(parseSavedLots('{"id":3}'), []);
  assert.deepEqual(parseSavedLots('[3,3,-1,0,"4",null,4]'), [3, 4]);
  assert.deepEqual(toggleSavedLot([3], 4), [3, 4]);
  assert.deepEqual(toggleSavedLot([3, 4], 3), [4]);
  assert.deepEqual(toggleSavedLot([3], NaN), [3]);
});
test('summary shares in-flight reads but rechecks on expiration and explicit retry', async () => {
  let time = 0, reads = 0;
  const read = createLotReader({ clock: () => time, loadItem: async id => ({ item_id: id, current_bid: ++reads }), loadBids: async () => [{ amount: 1 }] });
  const [a, b] = await Promise.all([read(3), read(3)]);
  assert.equal(reads, 1); assert.equal(a, b); assert.equal(a.bidCount, 1);
  assert.equal((await read(3)).current_bid, 1);
  time = 15001; assert.equal((await read(3)).current_bid, 2);
  assert.equal((await read(3, { fresh: true })).current_bid, 3);
  read.invalidate(3); assert.equal((await read(3)).current_bid, 4);
});
test('failed bid counts remain unknown; failed item reads can recover without stale cache', async () => {
  let failure = true;
  const read = createLotReader({ loadItem: async () => { if (failure) throw new Error('Offline'); return { current_bid: 0 }; }, loadBids: async () => { throw new Error('History offline'); } });
  await assert.rejects(read(3), /Offline/); failure = false;
  assert.deepEqual(await read(3), { current_bid: 0, bidCount: null });
});
