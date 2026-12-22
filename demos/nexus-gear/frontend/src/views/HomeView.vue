<script>
import { auth } from '../services/session.js';
import { watchlist } from '../services/watchlist.js';
import { search, categories as loadCategories } from '../services/coreService.js';
import AppIcon from '../components/AppIcon.vue';
import ItemCard from '../components/ItemCard.vue';
import ProductPhoto from '../components/ProductPhoto.vue';
import ProductFeature from '../components/ProductFeature.vue';
import catalogue from '../data/gear-catalogue.json';
import { featuredLots, closingLots } from '../utils/marketplace.js';
import { timeRemaining } from '../utils/format.js';
export default {
  components: { AppIcon, ItemCard, ProductPhoto, ProductFeature },
  data: () => ({ auth, watchlist, userId: '', error: '', q: '', status: '', includeEnded: false,
    categoryId: '', categoryChoices: [], categoryError: '', categoryLoading: false,
    categories: [
      { label: 'Graphics Cards', copy: 'Built for the next frame.', q: 'GeForce', name: 'NVIDIA GeForce RTX 5090 Founders Edition', tone: 'graphics' },
      { label: 'Keyboard', copy: 'Every input. Intentional.', q: 'keyboard', name: 'Razer Huntsman V3 Pro Mini 8KHz keyboard', tone: 'keyboard' },
      { label: 'Consoles', copy: 'A different level of play.', q: 'PlayStation', name: 'Sony PlayStation 5 Pro — 2TB', tone: 'console' }
    ], now: Date.now(), timer: null, featureIndex: 0, inventory: [], inventoryLoading: false, inventoryError: '', inventorySequence: 0,
    items: [], loading: false, searchError: '', offset: 0, limit: 6, hasNext: false, sequence: 0,
    applied: { q: '', status: '', category_id: '' } }),
  computed: {
    featured() { return featuredLots(this.inventory, this.now); },
    activeFeature() { return this.featured[this.featureIndex % (this.featured.length || 1)]; },
    visibleItems() { return this.includeEnded || this.applied.status === 'ARCHIVE' ? this.items : this.items.filter(lot => lot.end_date > this.now); },
    spotlight() { return this.inventory.find(lot => lot.name.includes('PG27UCWM') && lot.end_date > this.now); },
    ending() { return closingLots(this.inventory, this.now); },
    nextToClose() { return closingLots(this.inventory, this.now, Infinity); },
    selected() { return this.inventory.filter(lot => lot.end_date > this.now && ['Keyboard', 'Processor', 'Controller'].includes(catalogue.find(gear => gear.name === lot.name)?.category)).slice(0, 3); }
  },
  created() { this.categoryId = this.$route.query.category || ''; this.submitSearch(); this.loadInventory(); this.loadCategories(); },
  mounted() { this.timer = setInterval(() => { this.now = Date.now(); }, 1000); },
  beforeUnmount() { this.sequence++; this.inventorySequence++; clearInterval(this.timer); },
  watch: {
    'auth.session': function () { if (this.status || this.applied.status) { this.status = ''; this.submitSearch(); } },
    '$route.query.category': function (value) { this.categoryId = value || ''; this.submitSearch(); }
  },
  methods: {
    timeRemaining,
    catalogueName(lot) { return catalogue.find(gear => gear.name === lot.name)?.display_name || lot.name; },
    findMember() {
      if (!/^[1-9]\d*$/.test(this.userId) || !Number.isSafeInteger(Number(this.userId))) { this.error = 'Enter a positive whole-number member ID.'; return; }
      this.error = ''; this.$router.push(`/users/${this.userId}`);
    },
    submitSearch() { this.applied = { q: this.q.trim(), status: this.status, category_id: this.categoryId }; this.offset = 0; this.load(); },
    explore(query) { this.q = query; this.status = ''; this.categoryId = ''; this.submitSearch(); this.scrollToCollection(); },
    scrollToCollection() { document.getElementById('browse-heading')?.scrollIntoView({ behavior: window.matchMedia('(prefers-reduced-motion: reduce)').matches ? 'auto' : 'smooth', block: 'start' }); },
    exploreCategory(name) {
      const category = this.categoryChoices.find(choice => choice.name === name);
      if (!category) { this.categoryError = 'Categories are not available yet. Retry loading categories.'; return; }
      this.q = ''; this.status = ''; this.categoryId = category.category_id; this.submitSearch(); this.scrollToCollection();
    },
    async loadCategories() {
      this.categoryLoading = true; this.categoryError = '';
      try { this.categoryChoices = await loadCategories(); }
      catch (error) { this.categoryError = error.message; }
      finally { this.categoryLoading = false; }
    },
    async loadInventory() {
      const sequence = ++this.inventorySequence; this.inventoryLoading = true; this.inventoryError = '';
      try { const lots = await search({ limit: 100, offset: 0 }); if (sequence === this.inventorySequence) this.inventory = lots; }
      catch (error) { if (sequence === this.inventorySequence) this.inventoryError = error.message; }
      finally { if (sequence === this.inventorySequence) this.inventoryLoading = false; }
    },
    async load() {
      const requestId = ++this.sequence; this.loading = true; this.searchError = ''; this.items = [];
      try {
        const results = await search({ ...this.applied, limit: this.limit + 1, offset: this.offset });
        if (requestId !== this.sequence) return;
        this.hasNext = results.length > this.limit; this.items = results.slice(0, this.limit);
      } catch (error) { if (requestId === this.sequence) this.searchError = error.message; }
      finally { if (requestId === this.sequence) this.loading = false; }
    },
    async page(direction) {
      if (this.loading || (direction < 0 && this.offset === 0) || (direction > 0 && !this.hasNext)) return;
      this.offset = Math.max(0, this.offset + direction * this.limit);
      await this.load();
      await this.$nextTick();
      this.scrollToCollection();
      document.getElementById('browse-heading')?.focus({ preventScroll: true });
    }
  }
};
</script>
<template>
  <div class="exhibition-home">
    <section class="campaign-hero" aria-label="Featured auctions">
      <div class="campaign-topline page-width"><span>BID. BUILD. PLAY.</span><span>EXCEPTIONAL HARDWARE. YOUR NEXT MOVE.</span></div>
      <div class="page-width">
        <Transition name="feature-fade" mode="out-in"><ProductFeature v-if="activeFeature" :key="activeFeature.item_id" :item="activeFeature" :now="now" /><div v-else class="feature-fallback"><div class="eyebrow">NEXUS GEAR / GAMING HARDWARE AUCTIONS</div><h1>Hardware worth<br>bidding on.</h1><p v-if="inventoryLoading" role="status">Finding the featured lots…</p><div v-else-if="inventoryError" role="alert"><p>{{ inventoryError }}</p><button class="text-button" @click="loadInventory">Retry featured auctions</button></div><p v-else>New possibilities are on their way. Explore the collection or list your gear.</p><RouterLink class="button" to="/sell">Start selling<AppIcon name="arrow" /></RouterLink></div></Transition>
        <div v-if="featured.length" class="feature-selector" aria-label="Choose a featured auction"><button v-for="(lot, index) in featured" :key="lot.item_id" :aria-pressed="activeFeature?.item_id === lot.item_id" @click="featureIndex = index"><span class="slide-number">{{ String(index + 1).padStart(2, '0') }}</span><span class="slide-line" aria-hidden="true"></span><span class="slide-name">{{ catalogueName(lot) }}</span></button></div>
      </div>
    </section>
    <div class="marketplace-intro page-width"><span>PERFORMANCE HAS A SECOND CHAPTER.</span><p>A specialist marketplace for the hardware that moves you forward.</p><RouterLink to="/#browse-heading" class="quiet-link">Find your next upgrade<AppIcon name="arrow" /></RouterLink></div>
    <section class="auction-collection page-width" aria-labelledby="browse-heading">
      <div class="section-heading"><div><div class="eyebrow">THE MARKETPLACE / 01</div><h2 id="browse-heading" tabindex="-1">{{ applied.status === 'ARCHIVE' ? 'The archive.' : includeEnded ? 'All auctions.' : 'Live auctions.' }}</h2></div><p class="section-note">Great hardware. Real possibilities.</p></div>
      <form class="search-form" @submit.prevent="submitSearch"><div class="field"><label for="auction-search">Search the collection</label><div class="search-input"><AppIcon name="search" /><input id="auction-search" v-model="q" type="search" placeholder="Search a model or manufacturer"></div></div><div class="field category-filter"><label for="category-filter">Category</label><select id="category-filter" v-model="categoryId" :disabled="categoryLoading"><option value="">All categories</option><option v-for="category in categoryChoices" :key="category.category_id" :value="category.category_id">{{ category.name }}</option></select></div><div v-if="auth.isAuthenticated" class="field activity-filter"><label for="auction-status">My activity</label><select id="auction-status" v-model="status"><option value="">All activity</option><option value="OPEN">Selling</option><option value="BID">Bidding on</option><option value="ARCHIVE">Auctions ended</option></select></div><button class="button secondary" :disabled="loading">Search<AppIcon :name="loading ? 'spinner' : 'arrow'" /></button></form>
      <div v-if="categoryError" class="error-message" role="alert"><p>{{ categoryError }}</p><button class="text-button" @click="loadCategories">Retry categories</button></div><div class="collection-tools"><span v-if="applied.q">Title contains “{{ applied.q }}” <button class="text-button" :disabled="loading" @click="explore('')">Clear search</button></span><span v-else>Discover the next piece of your setup.</span><label v-if="applied.status !== 'ARCHIVE'" class="ended-toggle"><input v-model="includeEnded" type="checkbox">Include ended lots</label></div>
      <p v-if="watchlist.warning" class="error-message" role="status">{{ watchlist.warning }}</p><p v-if="loading" class="loading" role="status">Loading auctions…</p><div v-else-if="searchError" role="alert"><p class="error-message">{{ searchError }}</p><button class="button secondary" @click="load">Try again</button></div><p v-else-if="!visibleItems.length" class="empty-state" role="status">No matching lots on this page. Try another search, include ended lots, or continue to the next page when available.</p><div v-else class="item-grid"><ItemCard v-for="lot in visibleItems" :key="lot.item_id" :item="lot" :now="now" /></div>
      <div v-show="!searchError && (offset > 0 || hasNext)" class="pagination"><button class="button secondary" :disabled="loading || offset === 0" @click="page(-1)">Previous</button><span class="muted" role="status" aria-live="polite">Page {{ offset / limit + 1 }}</span><button class="button secondary" :disabled="loading || !hasNext" @click="page(1)">Next<AppIcon name="arrow" /></button></div>
    </section>
    <section id="gear-shortcuts" class="category-discovery page-width" aria-labelledby="gear-heading"><div class="section-heading"><div><div class="eyebrow">FIND YOUR DIRECTION / 02</div><h2 id="gear-heading">Built around your play.</h2></div><span class="section-note">Explore by category</span></div><div class="category-stories"><button v-for="category in categories" :key="category.q" class="category-story" :class="category.tone" :disabled="categoryLoading || !categoryChoices.length" @click="exploreCategory(category.label)"><div class="category-copy"><span class="eyebrow">{{ category.label }}</span><h3>{{ category.copy }}</h3><span class="editorial-action">Explore auctions<AppIcon name="arrow" /></span></div><ProductPhoto :item="{ name: category.name }" /></button></div></section>
    <section v-if="spotlight" class="hardware-story" aria-label="Featured hardware story"><div class="page-width"><ProductFeature :item="spotlight" :now="now" story /></div></section>
    <section class="ending-section page-width" aria-labelledby="ending-heading"><div class="section-heading"><div><div class="eyebrow">ON THE CLOCK / 03</div><h2 id="ending-heading">Ending soon.</h2></div><span class="section-note">Lots closing within 24 hours</span></div><p v-if="inventoryLoading" class="loading" role="status">Checking the collection…</p><div v-else-if="inventoryError" role="alert"><p>{{ inventoryError }}</p><button class="text-button" @click="loadInventory">Retry collection</button></div><template v-else><div v-if="ending.length" class="item-grid ending-grid"><ItemCard v-for="lot in ending" :key="lot.item_id" :item="lot" :now="now" /></div><template v-else><div class="ending-empty"><AppIcon name="clock" /><div><h3>A little more time to decide.</h3><p>No lots in this collection close within the next 24 hours.<template v-if="nextToClose.length"> These are next to close.</template></p></div></div><div v-if="nextToClose.length" class="closing-list" aria-label="Next lots to close"><RouterLink v-for="lot in nextToClose" :key="lot.item_id" :to="`/item/${lot.item_id}`"><ProductPhoto :item="lot" /><span><small>LOT {{ String(lot.item_id).padStart(4, '0') }}</small><strong>{{ catalogueName(lot) }}</strong></span><span class="closing-time">{{ timeRemaining(lot.end_date, now) }}<AppIcon name="diagonal" /></span></RouterLink></div></template></template><p v-if="inventory.length === 100" class="muted">Editorial selections and closing times cover the first 100 lots. Use marketplace pagination to browse further.</p></section>
    <section v-if="selected.length" class="select-section page-width" aria-labelledby="select-heading"><div class="section-heading"><div><div class="eyebrow">THE CONSIDERED COLLECTION / 04</div><h2 id="select-heading">NEXUS <span>SELECT</span></h2></div><p class="section-note">A few pieces worth a closer look.</p></div><div class="item-grid select-grid"><ItemCard v-for="lot in selected" :key="lot.item_id" :item="lot" :now="now" /></div></section>
    <section class="sell-feature" aria-labelledby="sell-heading"><div class="page-width sell-feature-inner"><div class="sell-feature-copy"><div class="eyebrow">MAKE ROOM FOR WHAT’S NEXT</div><h2 id="sell-heading">Your gear.<br>Your market.</h2><p>Turn unused hardware into your next upgrade.</p><RouterLink class="button" to="/sell">Start selling<AppIcon name="arrow" /></RouterLink></div><div class="sell-feature-visual" aria-hidden="true"><ProductPhoto :item="{ name: 'Razer Huntsman V3 Pro Mini 8KHz keyboard' }" /><ProductPhoto :item="{ name: 'Sony DualSense Edge controller — Midnight Black' }" /></div></div></section>
    <section class="community-section page-width" aria-labelledby="member-heading"><div class="community-copy"><div><div class="eyebrow">BUILT BY PLAYERS</div><h2 id="member-heading">People behind the performance.</h2><p>Explore a member’s profile and auction activity.</p></div></div><form class="member-form" novalidate @submit.prevent="findMember"><label for="member-id">Member ID</label><div class="inline-form"><input id="member-id" v-model="userId" inputmode="numeric" placeholder="Enter member ID" :aria-invalid="Boolean(error)" :aria-describedby="error ? 'member-error' : undefined"><button class="button secondary" type="submit">View profile<AppIcon name="arrow" /></button></div><p v-if="error" id="member-error" class="field-error" role="alert">{{ error }}</p></form></section>
  </div>
</template>
