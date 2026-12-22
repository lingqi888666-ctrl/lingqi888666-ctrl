<script>
import { bidHistory } from '../services/coreService.js';
import { formatBid, formatDate } from '../utils/format.js';
export default {
  props: { itemId: { type: Number, required: true }, revision: { type: Number, default: 0 } },
  data: () => ({ entries: [], loading: false, error: '', sequence: 0 }),
  computed: { requestKey() { return `${this.itemId}:${this.revision}`; } },
  watch: { requestKey: { immediate: true, handler: 'load' } },
  beforeUnmount() { this.sequence++; },
  methods: {
    formatBid, formatDate,
    async load() {
      const sequence = ++this.sequence;
      this.loading = true;
      this.error = '';
      try {
        const entries = await bidHistory(this.itemId);
        if (sequence === this.sequence) this.entries = entries;
      } catch (error) { if (sequence === this.sequence) this.error = error.message; }
      finally { if (sequence === this.sequence) this.loading = false; }
    }
  }
};
</script>
<template>
  <section class="auction-panel" aria-labelledby="history-heading" :aria-busy="loading">
    <div class="section-heading"><h2 id="history-heading">Bid history.</h2><button class="text-button" :disabled="loading" @click="load">Refresh history</button></div>
    <p v-if="loading" class="muted" role="status">Loading bid history…</p>
    <div v-if="error" role="alert"><p class="error-message">{{ error }}</p><button class="button secondary" @click="load">Retry bid history</button></div>
    <p v-else-if="!loading && !entries.length" class="muted">No bids have been placed.</p>
    <div v-if="entries.length" class="table-scroll"><table class="bid-table"><caption class="sr-only">Bids, newest first</caption><thead><tr><th scope="col">Bidder</th><th scope="col">Amount</th><th scope="col">Placed</th></tr></thead><tbody><tr v-for="(bid, index) in entries" :key="`${bid.user_id}-${bid.timestamp}-${index}`"><td><RouterLink class="quiet-link" :to="`/users/${bid.user_id}`">{{ bid.first_name }} {{ bid.last_name }}</RouterLink></td><td>{{ formatBid(bid.amount) }}</td><td>{{ formatDate(bid.timestamp) }}</td></tr></tbody></table></div>
  </section>
</template>
