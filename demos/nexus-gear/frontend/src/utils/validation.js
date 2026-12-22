import { localEndTimestamp } from './endDate.js';
export function validateAuth(form, register = false) {
  const errors = {};
  if (register) {
    if (!form.first_name?.trim()) errors.first_name = 'Enter your first name.';
    if (!form.last_name?.trim()) errors.last_name = 'Enter your last name.';
  }
  if (!form.email || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) errors.email = 'Enter a valid email address.';
  if (!form.password?.trim()) errors.password = 'Enter your password.';
  else if (register && (form.password.length < 8 || form.password.length > 30 || !/[a-z]/.test(form.password) ||
    !/[A-Z]/.test(form.password) || !/[0-9]/.test(form.password) || !/[^a-zA-Z0-9\s]/.test(form.password))) {
    errors.password = 'Use 8–30 characters with an uppercase letter, a lowercase letter, a number and a symbol.';
  }
  return errors;
}

export function itemPayload(form) {
  return { name: form.name, description: form.description, starting_bid: Number(form.starting_bid), end_date: localEndTimestamp(form.end_date),
    ...(form.category_ids?.length ? { category_ids: [...form.category_ids] } : {}) };
}

export function validateItem(form) {
  const errors = {};
  if (!form.name?.trim()) errors.name = 'Enter an auction title.';
  if (!form.description?.trim()) errors.description = 'Describe the equipment you are selling.';
  const payload = itemPayload(form);
  if (String(form.starting_bid).trim() === '' || !Number.isSafeInteger(payload.starting_bid) || payload.starting_bid < 0) {
    errors.starting_bid = 'Enter a non-negative whole-number starting bid.';
  }
  if (!Number.isSafeInteger(payload.end_date) || payload.end_date <= Date.now()) errors.end_date = 'Choose a future end date and time.';
  return errors;
}

export function validateBid(value, currentBid) {
  const amount = Number(value);
  if (String(value ?? '').trim() === '' || !Number.isSafeInteger(amount) || amount < 0) {
    return 'Enter a non-negative whole-number bid within the supported range.';
  }
  if (amount <= currentBid) return `Your bid must exceed the current bid of ${currentBid}.`;
  return '';
}

export function validateMessage(value, label) {
  return typeof value === 'string' && value.trim() ? '' : `Enter ${label}.`;
}
