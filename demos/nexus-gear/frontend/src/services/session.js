import { reactive } from 'vue';

export const sessionKey = 'aerobid-session';
export function parseSession(raw) {
  try {
    const data = JSON.parse(raw);
    return data && Number.isSafeInteger(data.user_id) && data.user_id > 0 &&
      typeof data.session_token === 'string' && /^[a-f0-9]{64}$/.test(data.session_token)
      ? { user_id: data.user_id, session_token: data.session_token } : null;
  } catch { return null; }
}

function readSession() {
  try { return parseSession(localStorage.getItem(sessionKey)); }
  catch { return null; }
}

export const auth = reactive({
  session: readSession(), notice: '', storageWarning: '',
  get isAuthenticated() { return Boolean(this.session); },
  setSession(value) {
    this.session = value ? parseSession(JSON.stringify(value)) : null;
    this.storageWarning = '';
    try {
      if (this.session) localStorage.setItem(sessionKey, JSON.stringify(this.session));
      else localStorage.removeItem(sessionKey);
    } catch {
      this.storageWarning = 'Browser storage is unavailable. Your session will last until this page is refreshed.';
    }
  },
  clearSession() { this.setSession(null); }
});

if (typeof window !== 'undefined') {
  window.addEventListener('storage', event => {
    if (event.storageArea === window.localStorage && (event.key === sessionKey || event.key === null)) {
      auth.session = parseSession(event.newValue);
      auth.notice = auth.session ? '' : 'You have signed out in another tab. Please sign in again.';
    }
  });
}
