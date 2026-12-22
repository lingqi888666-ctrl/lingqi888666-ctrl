import { test } from 'node:test';
import assert from 'node:assert/strict';
import { createServer } from 'vite';
import { fileURLToPath } from 'node:url';

test('pagination loads the correct offset and restores collection position after rendering', async t => {
  const server = await createServer({ root: fileURLToPath(new URL('../', import.meta.url)), server: { middlewareMode: true }, appType: 'custom' });
  try {
    const { default: Home } = await server.ssrLoadModule('/src/views/HomeView.vue');
    const calls = [];
    const previousDocument = globalThis.document;
    globalThis.document = { getElementById: id => ({ focus: options => calls.push(['focus', id, options.preventScroll]) }) };
    t.after(() => { if (previousDocument === undefined) delete globalThis.document; else globalThis.document = previousDocument; });
    const context = { offset: 6, limit: 6, loading: false, hasNext: false,
      async load() { calls.push(['load', this.offset]); }, async $nextTick() { calls.push(['render']); },
      scrollToCollection() { calls.push(['scroll']); } };
    await Home.methods.page.call(context, -1);
    assert.equal(context.offset, 0);
    assert.deepEqual(calls, [['load', 0], ['render'], ['scroll'], ['focus', 'browse-heading', true]]);
    calls.length = 0;
    await Home.methods.page.call(context, -1);
    await Home.methods.page.call(context, 1);
    assert.deepEqual(calls, []);
    context.hasNext = true;
    await Home.methods.page.call(context, 1);
    assert.equal(context.offset, 6);
    context.loading = true; calls.length = 0;
    await Home.methods.page.call(context, -1);
    assert.deepEqual(calls, []);
  } finally { await server.close(); }
});
