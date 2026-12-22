<script>
import { watchlist, toggleWatchlist } from '../services/watchlist.js';
import { item } from '../services/coreService.js';
import ItemCard from '../components/ItemCard.vue';
export default {
  components: { ItemCard },
  data: () => ({ watchlist, items: [], unavailable: [], loading: false, sequence: 0, now: Date.now(), timer: null }),
  watch: { 'watchlist.ids': { immediate: true, handler: 'load' } },
  mounted() { this.timer = setInterval(() => { this.now = Date.now(); }, 1000); },
  beforeUnmount() { this.sequence++; clearInterval(this.timer); },
  methods: {
    toggleWatchlist,
    async load() {
      const sequence = ++this.sequence; this.loading = true;
      const ids = [...watchlist.ids];
      const values = await Promise.allSettled(ids.map(id => item(id)));
      if (sequence !== this.sequence) return;
      this.items = values.filter(value => value.status === 'fulfilled').map(value => value.value);
      this.unavailable = ids.filter((id, index) => values[index].status === 'rejected');
      this.loading = false;
    }
  }
};
</script>
<template>
  <div class="watchlist-page page-width"><div class="eyebrow">YOUR NEXT POSSIBILITIES</div><h1>Your watchlist.</h1><p class="muted">Saved on this browser. Prices are snapshots; open a lot to refresh its details.</p><p v-if="watchlist.warning" class="error-message" role="status">{{ watchlist.warning }}</p>
    <p v-if="loading" class="loading" role="status">Checking your saved lots…</p>
    <template v-else><div v-if="!watchlist.ids.length" class="watchlist-empty"><h2>Keep an eye on something good.</h2><p>Save a lot with the bookmark button to find it here.</p><RouterLink class="button" to="/#browse-heading">Explore auctions</RouterLink></div><div v-else class="item-grid"><ItemCard v-for="lot in items" :key="lot.item_id" :item="lot" :now="now" /></div>
    <div v-if="unavailable.length" class="form-panel"><p>Some saved lots could not be loaded. They may be unavailable or the service may be offline.</p><button class="text-button" @click="load">Retry saved lots</button><div v-for="id in unavailable" :key="id"><span>Lot #{{ id }}</span> <button class="text-button" @click="toggleWatchlist(id)">Remove from watchlist</button></div></div></template>
  </div>
</template>
