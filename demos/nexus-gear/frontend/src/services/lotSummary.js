import { item, bidHistory } from './coreService.js';

// Public data only. Share in-flight reads across cards and editorial features.
export function createLotReader({ loadItem = item, loadBids = bidHistory, clock = Date.now } = {}) {
  const cache = new Map();
  const read = function (id, { fresh = false } = {}) {
    const key = Number(id);
    const saved = cache.get(key);
    if (!fresh && saved && saved.expires > clock()) return saved.promise;
    const entry = { expires: clock() + 15000 };
    entry.promise = Promise.allSettled([loadItem(key), loadBids(key)]).then(([details, bids]) => {
      if (details.status === 'rejected') throw details.reason;
      return { ...details.value, bidCount: bids.status === 'fulfilled' ? bids.value.length : null };
    }).catch(error => { if (cache.get(key) === entry) cache.delete(key); throw error; });
    cache.set(key, entry);
    // Keep long browsing sessions bounded.
    if (cache.size > 200) cache.delete(cache.keys().next().value);
    return entry.promise;
  };
  read.invalidate = id => cache.delete(Number(id));
  return read;
}
export const lotSummary = createLotReader();
