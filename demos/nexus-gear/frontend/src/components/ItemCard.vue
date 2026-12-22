<script>
import { formatDate, formatBid, timeRemaining } from '../utils/format.js';
import { lotSummary } from '../services/lotSummary.js';
import ProductPhoto from './ProductPhoto.vue';
import AppIcon from './AppIcon.vue';
import catalogue from '../data/gear-catalogue.json';
import WatchButton from './WatchButton.vue';
import LiquidGlass from './LiquidGlass.vue';
export default {
  components: { ProductPhoto, AppIcon, WatchButton, LiquidGlass },
  props: { item: { type: Object, required: true }, now: { type: Number, required: true } },
  data: () => ({ details: null, priceLoading: false, priceError: '', sequence: 0 }),
  computed: { gear() { return catalogue.find(gear => gear.name === this.item.name); } },
  watch: { 'item.item_id': { immediate: true, handler: 'loadPrice' } },
  beforeUnmount() { this.sequence++; },
  methods: {
    formatDate, formatBid, timeRemaining,
    async loadPrice(fresh = false) {
      const request = ++this.sequence;
      this.priceLoading = true;
      this.priceError = '';
      this.details = null;
      try { const details = await lotSummary(this.item.item_id, { fresh: fresh === true }); if (request === this.sequence) this.details = details; }
      catch (error) { if (request === this.sequence) this.priceError = error.message; }
      finally { if (request === this.sequence) this.priceLoading = false; }
    }
  }
};
</script>
<template>
  <article class="item-card" :data-item-id="item.item_id">
    <LiquidGlass :seed="item.item_id" />
    <WatchButton :item="item" compact />
    <RouterLink class="item-photo-link" :to="`/item/${item.item_id}`" :aria-label="`View ${item.name}`"><ProductPhoto :item="{ ...item, image_url: details?.image_url }" /></RouterLink>
    <div class="item-card-content">
      <div class="card-kicker"><span>{{ gear?.category || 'Auction' }}</span><span>No. {{ String(item.item_id).padStart(2, '0') }}</span></div>
      <h3><RouterLink :to="`/item/${item.item_id}`">{{ gear?.display_name || item.name }}</RouterLink></h3>
      <p v-if="gear" class="card-spec">{{ gear.spec }}</p>
      <p v-else class="card-description">{{ item.description }}</p>
      <div class="card-bottom">
        <div class="card-auction-meta">
          <div class="card-price"><span class="meta-label">Current bid</span><strong v-if="details">{{ formatBid(details.current_bid) }}</strong><span v-else-if="priceLoading" class="price-loading" role="status">Loading…</span><template v-else><span class="price-loading" role="status">Price unavailable</span><button class="text-button price-retry" :title="priceError" @click="loadPrice(true)">Retry price</button></template></div>
          <div class="card-time"><span class="meta-label"><AppIcon name="clock" />{{ item.end_date <= now ? 'Status' : 'Ends in' }}</span><span :title="formatDate(item.end_date)">{{ timeRemaining(item.end_date, now) }}</span></div>
        </div>
        <p class="card-seller"><span v-if="details?.bidCount !== null && details?.bidCount !== undefined">{{ details.bidCount }} {{ details.bidCount === 1 ? 'bid' : 'bids' }} · </span>By <RouterLink :to="`/users/${item.creator_id}`">{{ item.first_name }} {{ item.last_name }}</RouterLink></p>
        <RouterLink class="card-action" :to="`/item/${item.item_id}`">{{ item.end_date <= now ? 'View auction' : 'View & bid' }}<AppIcon name="arrow" /></RouterLink>
      </div>
    </div>
  </article>
</template>
