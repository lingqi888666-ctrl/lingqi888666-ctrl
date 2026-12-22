<script>
import ProductPhoto from './ProductPhoto.vue';
import AppIcon from './AppIcon.vue';
import WatchButton from './WatchButton.vue';
import catalogue from '../data/gear-catalogue.json';
import { lotSummary } from '../services/lotSummary.js';
import { formatBid, timeRemaining } from '../utils/format.js';
export default {
  components: { ProductPhoto, AppIcon, WatchButton },
  props: { item: { type: Object, required: true }, now: { type: Number, required: true }, story: Boolean },
  data: () => ({ details: null, loading: false, error: '', sequence: 0 }),
  computed: {
    gear() { return catalogue.find(value => value.name === this.item.name); },
    title() { return this.gear?.display_name || this.item.name; },
    closed() { return this.item.end_date <= this.now; },
    tone() { return this.gear?.category === 'Console' ? 'console' : this.gear?.category === 'Display' ? 'display' : 'graphics'; }
  },
  watch: { 'item.item_id': { immediate: true, handler: 'load' } },
  beforeUnmount() { this.sequence++; },
  methods: {
    formatBid, timeRemaining,
    async load(fresh = false) {
      const sequence = ++this.sequence; this.loading = true; this.error = ''; this.details = null;
      try { const value = await lotSummary(this.item.item_id, { fresh: fresh === true }); if (sequence === this.sequence) this.details = value; }
      catch (error) { if (sequence === this.sequence) this.error = error.message; }
      finally { if (sequence === this.sequence) this.loading = false; }
    }
  }
};
</script>
<template>
  <div class="product-feature" :class="[tone, { 'product-story': story }]">
    <div class="feature-intro">
      <div class="feature-eyebrow"><span class="lot-status" :class="{ closed }">{{ closed ? 'CLOSED' : 'LIVE' }}</span><span>LOT {{ String(item.item_id).padStart(4, '0') }}<template v-if="story"> / NEXUS SPOTLIGHT</template></span></div>
      <p class="feature-category">{{ story ? 'THE FLAGSHIP DISPLAY' : (gear?.category || 'FEATURED AUCTION') }}</p>
      <component :is="story ? 'h2' : 'h1'" class="feature-title">{{ title }}</component>
      <p class="feature-spec">{{ gear?.spec || 'Discover the details. Make it yours.' }}</p>
      <p v-if="story" class="feature-story-copy">OLED clarity.<br>Competitive speed.</p>
    </div>
    <RouterLink class="feature-visual" :to="`/item/${item.item_id}`" :aria-label="`View featured ${item.name}`"><ProductPhoto :item="{ ...item, image_url: details?.image_url }" :eager="!story" /><span class="feature-image-note">{{ details?.image_url ? 'SELLER PRODUCT PHOTO' : 'MODEL REFERENCE IMAGE' }}</span></RouterLink>
    <div class="feature-auction">
      <div class="feature-bid"><span class="meta-label">Current bid</span><strong v-if="details">{{ formatBid(details.current_bid) }}</strong><span v-else-if="loading" class="feature-price-state" role="status">Loading price…</span><div v-else><span class="muted">Price unavailable</span><button class="text-button" :title="error" @click="load(true)">Retry price</button></div></div>
      <div class="feature-timing"><span v-if="details?.bidCount !== null && details?.bidCount !== undefined">{{ details.bidCount }} {{ details.bidCount === 1 ? 'bid' : 'bids' }}</span><span v-else>Bid count unavailable</span><span class="feature-countdown"><AppIcon name="clock" />{{ timeRemaining(item.end_date, now) }}</span></div>
      <div class="feature-actions"><RouterLink class="button" :to="`/item/${item.item_id}${closed ? '' : '#bid-heading'}`">{{ closed ? 'View auction' : 'Place bid' }}<AppIcon name="arrow" /></RouterLink><RouterLink class="feature-view" :to="`/item/${item.item_id}`">View lot<AppIcon name="diagonal" /></RouterLink><WatchButton :item="item" compact /></div>
    </div>
  </div>
</template>
