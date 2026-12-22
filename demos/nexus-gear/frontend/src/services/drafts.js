import { reactive } from 'vue';
import { createDraftStore, draftsKey } from '../utils/drafts.js';
const store = createDraftStore(() => window.localStorage);
export const drafts = reactive({ entries: [], error: '' });
export function refreshDrafts() {
  try { drafts.entries = store.list(); drafts.error = ''; }
  catch (error) { drafts.error = error.message; }
}
export function saveDraft(form, id, revision) {
  const entry = store.save(form, id, revision); refreshDrafts(); return entry;
}
export function removeDraft(id, revision) { store.remove(id, revision); refreshDrafts(); }
if (typeof window !== 'undefined') {
  refreshDrafts();
  window.addEventListener('storage', event => { if (event.key === draftsKey || event.key === null) refreshDrafts(); });
}
