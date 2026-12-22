import { auth } from './session.js';

export const baseURL = (import.meta.env?.VITE_API_BASE_URL || '/api').replace(/\/$/, '');
export class ApiError extends Error {
  constructor(message, status = 0) { super(message); this.status = status; }
}

export async function request(path, { method = 'GET', body, authenticated = false, raw = false, contentType = 'application/json' } = {}) {
  const headers = { Accept: 'application/json' };
  if (body !== undefined) headers['Content-Type'] = raw ? contentType : 'application/json';
  const token = authenticated ? auth.session?.session_token : undefined;
  if (authenticated && !token) throw new ApiError('Please sign in to continue.', 401);
  if (token) headers['X-Authorization'] = token;
  const controller = new AbortController();
  const timeout = setTimeout(() => controller.abort(), 15000);
  try {
    const response = await fetch(baseURL + path, {
      method, headers, signal: controller.signal, body: body === undefined ? undefined : raw ? body : JSON.stringify(body)
    });
    const text = await response.text();
    let data = null;
    if (response.headers.get('content-type')?.includes('application/json') && text) {
      try { data = JSON.parse(text); } catch { throw new ApiError('The server returned an unreadable response.', response.status); }
    }
    if (!response.ok) {
      if (response.status === 401 && token && auth.session?.session_token === token) {
        auth.clearSession();
        auth.notice = 'Your session is no longer valid. Please sign in again.';
      }
      throw new ApiError(data?.error_message || ({
        400: 'Please check your details and try again.', 401: 'Please sign in again.',
        403: 'You do not have permission for this action.', 404: 'This resource could not be found.'
      }[response.status]) || 'The service is unavailable. Please try again.', response.status);
    }
    return data;
  } catch (error) {
    if (error instanceof ApiError) throw error;
    throw new ApiError(error.name === 'AbortError' ? 'The request timed out. Please try again.' : 'Unable to connect. Check your connection and try again.');
  } finally { clearTimeout(timeout); }
}
