export const draftsKey = 'nexus-gear-drafts:v1';
const fields = ['name', 'description', 'starting_bid', 'end_date'];
export function draftForm(value = {}) {
  return Object.fromEntries([...fields.map(key => [key, typeof value[key] === 'string' ? value[key] :
    key === 'starting_bid' && Number.isFinite(value[key]) ? String(value[key]) : '']),
    ['category_ids', Array.isArray(value.category_ids) ? [...new Set(value.category_ids.filter(id => Number.isSafeInteger(id) && id > 0))].slice(0, 13) : []],
    ['image_data', typeof value.image_data === 'string' && value.image_data.length <= 350000 && /^data:image\/jpeg;base64,[A-Za-z0-9+/]+=*$/.test(value.image_data) ? value.image_data : '']]);
}
export function parseDrafts(raw) {
  if (raw === null) return [];
  let value;
  try { value = JSON.parse(raw); } catch { throw new Error('Saved draft data cannot be read. It has been preserved; restore or export your browser data before replacing it.'); }
  if (!Array.isArray(value) || value.length > 100 || value.some(entry => !entry || typeof entry.id !== 'string' ||
      !/^[a-zA-Z0-9-]{1,80}$/.test(entry.id) || !Number.isSafeInteger(entry.revision) || entry.revision < 1 ||
      !Number.isSafeInteger(entry.updated_at) || !entry.form || typeof entry.form !== 'object') ||
      new Set(value.map(entry => entry.id)).size !== value.length) {
    throw new Error('Saved draft data has an unsupported format. Your stored data has been preserved.');
  }
  return value.map(entry => ({ id: entry.id, revision: entry.revision, updated_at: entry.updated_at, form: draftForm(entry.form) }));
}
export function createDraftStore(storage, makeId = () => crypto.randomUUID(), now = () => Date.now()) {
  function list() {
    try { return parseDrafts(storage().getItem(draftsKey)).sort((a, b) => b.updated_at - a.updated_at); }
    catch (error) { throw new Error(error instanceof Error && error.message.startsWith('Saved draft') ? error.message : 'Browser storage is unavailable. Your changes have not been saved.'); }
  }
  function write(rows) {
    try { storage().setItem(draftsKey, JSON.stringify(rows)); }
    catch { throw new Error('Could not save drafts to browser storage. Keep this form open and try again.'); }
  }
  function existing(rows, id, revision) {
    const entry = rows.find(entry => entry.id === id);
    if (!entry) throw new Error('This draft was removed in another tab. Save a new draft to keep your changes.');
    if (entry.revision !== revision) throw new Error('This draft changed in another tab. Reopen it before saving or deleting; your current form is unchanged.');
    return entry;
  }
  return {
    list,
    save(form, id, revision) {
      const rows = list();
      if (id) existing(rows, id, revision);
      else if (rows.length >= 100) throw new Error('You have 100 drafts. Remove an unwanted draft before saving another.');
      const entry = { id: id || makeId(), revision: id ? revision + 1 : 1, updated_at: now(), form: draftForm(form) };
      write([entry, ...rows.filter(row => row.id !== id)]);
      return entry;
    },
    remove(id, revision) {
      const rows = list(); existing(rows, id, revision);
      write(rows.filter(row => row.id !== id));
    }
  };
}
