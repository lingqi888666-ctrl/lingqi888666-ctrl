export function formatDate(value) {
  try { return new Intl.DateTimeFormat('en', { dateStyle: 'medium', timeStyle: 'short' }).format(value); }
  catch { return 'End time unavailable'; }
}
export const formatBid = value => new Intl.NumberFormat('en').format(value);

export function timeRemaining(end, now = Date.now()) {
  if (!Number.isFinite(end) || !Number.isFinite(now)) return 'Time unavailable';
  const seconds = Math.max(0, Math.ceil((end - now) / 1000));
  if (!seconds) return 'Auction ended';
  const days = Math.floor(seconds / 86400);
  const hours = Math.floor(seconds % 86400 / 3600);
  if (days) return `${days}d ${String(hours).padStart(2, '0')}h`;
  return [hours, Math.floor(seconds % 3600 / 60), seconds % 60].map(value => String(value).padStart(2, '0')).join(' : ');
}
