<script>
import { auth } from '../services/session.js';
import { placeBid } from '../services/coreService.js';
import { lotSummary } from '../services/lotSummary.js';
import { validateBid } from '../utils/validation.js';
import { formatBid } from '../utils/format.js';
export default {
  props: { item: { type: Object, required: true }, now: { type: Number, required: true } },
  emits: ['refresh'],
  data: () => ({ auth, amount: '', fieldError: '', error: '', success: '', busy: false }),
  computed: {
    isSeller() { return auth.session?.user_id === this.item.creator_id; },
    closed() { return this.item.end_date <= this.now; },
    signIn() { return { path: '/login', query: { redirect: `/item/${this.item.item_id}` } }; }
  },
  watch: {
    'auth.session': function () { this.amount = ''; this.fieldError = ''; this.error = ''; this.success = ''; }
  },
  methods: {
    formatBid,
    async submit() {
      if (this.busy || !auth.isAuthenticated || this.isSeller || this.closed) return;
      this.fieldError = validateBid(this.amount, this.item.current_bid);
      this.error = '';
      this.success = '';
      if (this.fieldError) { this.$refs.amount.focus(); return; }
      this.busy = true;
      try {
        await placeBid(this.item.item_id, Number(this.amount));
        lotSummary.invalidate(this.item.item_id);
        this.amount = '';
        this.success = 'Your bid has been accepted.';
        this.$emit('refresh');
      } catch (error) {
        this.error = error.message;
        if (error.status === 400) { lotSummary.invalidate(this.item.item_id); this.$emit('refresh'); }
      } finally { this.busy = false; }
    }
  }
};
</script>
<template>
  <section class="auction-panel bid-panel" aria-labelledby="bid-heading">
    <h2 id="bid-heading">Place a bid.</h2>
    <p v-if="closed" class="muted" role="status">Bidding has ended for this auction.</p>
    <p v-else-if="!auth.isAuthenticated" class="muted"><RouterLink class="quiet-link" :to="signIn">Sign in to bid</RouterLink> on this auction.</p>
    <p v-else-if="isSeller" class="muted">You are the seller. You cannot bid on your own auction.</p>
    <form v-else class="action-form" novalidate :aria-busy="busy" @submit.prevent="submit">
      <p class="muted">Enter a whole-number amount above {{ formatBid(item.current_bid) }}.</p>
      <p v-if="error" class="error-message" role="alert">{{ error }}</p>
      <p v-if="success" class="success-message" role="status">{{ success }}</p>
      <div class="field"><label for="bid-amount">Your bid</label><input id="bid-amount" ref="amount" v-model="amount" type="number" min="0" step="1" required :disabled="busy" :aria-invalid="Boolean(fieldError)" :aria-describedby="fieldError ? 'bid-error' : undefined" @input="fieldError = ''"><p v-if="fieldError" id="bid-error" class="field-error">{{ fieldError }}</p></div>
      <button class="button" :disabled="busy">{{ busy ? 'Submitting bid…' : 'Place bid' }}</button>
    </form>
  </section>
</template>
