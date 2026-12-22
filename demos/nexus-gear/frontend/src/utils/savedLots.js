export const savedLotsKey = 'nexus-gear-watchlist:v1';
export function parseSavedLots(value) {
  try {
    const ids = JSON.parse(value);
    return Array.isArray(ids) ? [...new Set(ids.filter(id => Number.isSafeInteger(id) && id > 0))].slice(0, 200) : [];
  } catch { return []; }
}
export function toggleSavedLot(ids, id) {
  if (!Number.isSafeInteger(id) || id < 1) return ids;
  return ids.includes(id) ? ids.filter(value => value !== id) : [...ids, id].slice(-200);
}
