<script>
import { auth } from '../services/session.js';
import { item as loadItem } from '../services/coreService.js';
import { formatDate, formatBid, timeRemaining } from '../utils/format.js';
import BidForm from '../components/BidForm.vue';
import BidHistory from '../components/BidHistory.vue';
import QuestionsPanel from '../components/QuestionsPanel.vue';
import ProductPhoto from '../components/ProductPhoto.vue';
import WatchButton from '../components/WatchButton.vue';
import catalogue from '../data/gear-catalogue.json';
import { watchlist } from '../services/watchlist.js';
export default {
  components: { BidForm, BidHistory, QuestionsPanel, ProductPhoto, WatchButton },
  computed: { gear() { return catalogue.find(gear => gear.name === this.item?.name); } },
  data: () => ({ auth, watchlist, item: null, loading: false, error: '', sequence: 0,
    refreshing: false, refreshError: '', historyRevision: 0, now: Date.now(), timer: null }),
  watch: { '$route.params.id': { immediate: true, handler: 'load' } },
  mounted() { this.timer = setInterval(() => { this.now = Date.now(); }, 1000); },
  beforeUnmount() { this.sequence++; clearInterval(this.timer); },
  methods: {
    formatDate, formatBid, timeRemaining,
    async refresh() {
      const sequence = ++this.sequence;
      this.refreshing = true;
      this.refreshError = '';
      this.historyRevision++;
      try {
        const data = await loadItem(this.$route.params.id);
        if (sequence === this.sequence) this.item = data;
      } catch (error) { if (sequence === this.sequence) this.refreshError = error.message; }
      finally { if (sequence === this.sequence) this.refreshing = false; }
    },
    async load() {
      const requestId = ++this.sequence;
      this.loading = true;
      this.error = '';
      this.item = null;
      try {
        const data = await loadItem(this.$route.params.id);
        if (requestId === this.sequence) this.item = data;
      } catch (error) { if (requestId === this.sequence) this.error = error.message; }
      finally {
        if (requestId === this.sequence) {
          this.loading = false;
          await this.$nextTick();
          if (requestId === this.sequence && this.$route.hash === '#bid-heading') document.getElementById('bid-heading')?.scrollIntoView({ behavior: window.matchMedia('(prefers-reduced-motion: reduce)').matches ? 'auto' : 'smooth', block: 'start' });
        }
      }
    }
  }
};
</script>
<template>
  <div class="auction-page page-width">
    <RouterLink class="quiet-link" to="/">Back to auctions</RouterLink>
    <p v-if="loading" class="loading" role="status">Loading auction…</p>
    <div v-else-if="error" class="profile-error form-panel" role="alert"><h1>Unable to load this auction.</h1><p>{{ error }}</p><button class="button" @click="load">Try again</button></div>
    <article v-else-if="item" class="auction-detail">
      <p v-if="auth.notice" class="success-message" role="status">{{ auth.notice }}</p>
      <div class="auction-overview grid gap-8 lg:grid-cols-2">
      <ProductPhoto :item="item" credits eager />
      <div class="auction-summary">
      <div class="eyebrow">AUCTION #{{ item.item_id }}</div>
      <h1>{{ item.name }}</h1>
      <div v-if="item.categories?.length" class="category-tags" aria-label="Auction categories"><RouterLink v-for="category in item.categories" :key="category.category_id" :to="{ path: '/', query: { category: category.category_id }, hash: '#browse-heading' }">{{ category.name }}</RouterLink></div>
      <p class="muted auction-status" :class="{ ended: item.end_date <= now }" role="status">{{ item.end_date <= now ? 'Auction ended' : 'Bidding open' }}</p>
      <p class="item-description">{{ item.description }}</p>
      <p>Seller: <RouterLink class="quiet-link" :to="`/users/${item.creator_id}`">{{ item.first_name }} {{ item.last_name }}</RouterLink></p>
      <dl class="auction-facts"><div><dt>Current bid</dt><dd>{{ formatBid(item.current_bid) }}</dd></div><div><dt>Starting bid</dt><dd>{{ formatBid(item.starting_bid) }}</dd></div><div><dt>Time remaining</dt><dd class="detail-countdown">{{ timeRemaining(item.end_date, now) }}</dd><small>{{ formatDate(item.end_date) }}</small></div></dl>
      <p v-if="item.current_bid_holder" class="muted">Current bidder: <RouterLink class="quiet-link" :to="`/users/${item.current_bid_holder.user_id}`">{{ item.current_bid_holder.first_name }} {{ item.current_bid_holder.last_name }}</RouterLink></p>
      <p v-if="item.end_date <= now" class="muted" role="status">{{ item.current_bid_holder ? 'Winning bidder' : 'No winning bid recorded' }}<template v-if="item.current_bid_holder">: {{ item.current_bid_holder.first_name }} {{ item.current_bid_holder.last_name }}</template></p>
      <WatchButton :item="item" />
      <p v-if="watchlist.warning" class="error-message" role="status">{{ watchlist.warning }}</p>
      <div class="refresh-actions"><button class="text-button" :disabled="refreshing" @click="refresh">{{ refreshing ? 'Refreshing auction…' : 'Refresh auction' }}</button><p v-if="refreshError" class="error-message" role="alert">Unable to refresh auction details: {{ refreshError }} Use Refresh auction to try again.</p></div>
      <BidForm :item="item" :now="now" @refresh="refresh" />
      </div>
      </div>
      <section class="auction-panel" aria-labelledby="product-details-heading"><div class="eyebrow">KNOW THE LOT</div><h2 id="product-details-heading">Product details.</h2><dl class="lot-information"><div v-if="gear"><dt>Model specifications</dt><dd>{{ gear.spec }}</dd></div><div><dt>Condition & accessories</dt><dd>Refer to the seller’s description above. Ask the seller to confirm anything not specified.</dd></div><div><dt>Shipping & collection</dt><dd>Not specified in the core listing. Confirm arrangements with the seller through the questions below.</dd></div><div><dt>Seller</dt><dd><RouterLink class="quiet-link" :to="`/users/${item.creator_id}`">{{ item.first_name }} {{ item.last_name }} · Member #{{ item.creator_id }}</RouterLink></dd></div></dl></section>
      <BidHistory :item-id="item.item_id" :revision="historyRevision" />
      <QuestionsPanel :item="item" />
    </article>
  </div>
</template>
