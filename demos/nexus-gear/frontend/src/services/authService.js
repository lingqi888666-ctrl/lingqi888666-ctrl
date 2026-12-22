import { request } from './api.js';
export const register = user => request('/users', { method: 'POST', body: user });
export const login = credentials => request('/login', { method: 'POST', body: credentials });
export const logout = () => request('/logout', { method: 'POST', authenticated: true });
export const profile = userId => request(`/users/${encodeURIComponent(userId)}`);
