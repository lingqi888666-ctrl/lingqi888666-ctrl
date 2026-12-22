import { request } from './api.js';

const resourceId = value => encodeURIComponent(value);
export function search(filters = {}) {
  const query = new URLSearchParams();
  for (const key of ['q', 'status', 'category_id', 'limit', 'offset']) {
    if (filters[key] !== undefined && filters[key] !== '') query.set(key, filters[key]);
  }
  return request(`/search?${query}`, { authenticated: Boolean(filters.status) });
}
export const item = id => request(`/item/${resourceId(id)}`);
export const categories = () => request('/categories');
export const createItem = body => request('/item', { method: 'POST', body, authenticated: true });
export const bidHistory = id => request(`/item/${resourceId(id)}/bid`);
export const placeBid = (id, amount) => request(`/item/${resourceId(id)}/bid`, { method: 'POST', body: { amount }, authenticated: true });
export const questions = id => request(`/item/${resourceId(id)}/question`);
export const askQuestion = (id, question_text) => request(`/item/${resourceId(id)}/question`, { method: 'POST', body: { question_text }, authenticated: true });
export const answerQuestion = (id, answer_text) => request(`/question/${resourceId(id)}`, { method: 'POST', body: { answer_text }, authenticated: true });
