export function loginRedirect(to, authenticated) {
  return to.meta.requiresAuth && !authenticated ? { path: '/login', query: { redirect: to.fullPath } } : undefined;
}

export function safeReturnPath(value) {
  return typeof value === 'string' && /^(?:\/account|\/sell|\/item\/[1-9]\d*)(?:\?[^#]*)?$/.test(value)
    ? value : '/account';
}
