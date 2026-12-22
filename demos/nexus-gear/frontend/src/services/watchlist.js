import { reactive } from 'vue';
import { parseSavedLots, toggleSavedLot, savedLotsKey } from '../utils/savedLots.js';

export const watchlist = reactive({ ids: [], warning: '' });
if (typeof window !== 'undefined') {
  try { watchlist.ids = parseSavedLots(window.localStorage.getItem(savedLotsKey)); }
  catch { watchlist.warning = 'Browser storage is unavailable. Saved lots will last for this session only.'; }
  window.addEventListener('storage', event => {
    if (event.key === savedLotsKey || event.key === null) watchlist.ids = parseSavedLots(event.newValue);
  });
}
export function toggleWatchlist(id) {
  watchlist.ids = toggleSavedLot(watchlist.ids, Number(id));
  try { window.localStorage.setItem(savedLotsKey, JSON.stringify(watchlist.ids)); watchlist.warning = ''; }
  catch { watchlist.warning = 'Could not save to browser storage. Your watchlist is available for this session only.'; }
}
