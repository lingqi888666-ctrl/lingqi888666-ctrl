const preferred = ['NVIDIA GeForce RTX 5090 Founders Edition', 'ASUS ROG Swift OLED PG27UCWM monitor', 'Sony PlayStation 5 Pro — 2TB'];
export function featuredLots(items, now) {
  const live = items.filter(item => item.end_date > now);
  const featured = preferred.map(name => live.find(item => item.name === name)).filter(Boolean);
  return featured.length ? featured : live.slice(0, 3);
}
export function closingLots(items, now, within = 86400000) {
  return items.filter(item => item.end_date > now && item.end_date - now <= within)
    .sort((a, b) => a.end_date - b.end_date || a.item_id - b.item_id).slice(0, 3);
}
