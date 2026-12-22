<script>
import { auth } from '../services/session.js';
import { profile } from '../services/authService.js';
import { formatDate } from '../utils/format.js';
import AppIcon from '../components/AppIcon.vue';
import ProductPhoto from '../components/ProductPhoto.vue';
export default {
  components: { AppIcon, ProductPhoto },
  data: () => ({ auth, member: null, loading: false, error: '', sequence: 0, groups: [
    { key: 'selling', title: 'Selling', icon: 'box', empty: 'No active auctions for sale yet.' },
    { key: 'bidding_on', title: 'Bidding on', icon: 'bid', empty: 'No active bidding activity yet.' },
    { key: 'auctions_ended', title: 'Auctions ended', icon: 'clock', empty: 'No completed auctions yet.' }
  ] }),
  computed: { userId() { return this.$route.params.userId || auth.session?.user_id; } },
  watch: { userId: { handler: 'load', immediate: true } },
  beforeUnmount() { this.sequence++; },
  methods: {
    formatDate,
    async load() {
      const requestId = ++this.sequence;
      this.loading = true;
      this.error = '';
      this.member = null;
      try {
        const data = await profile(this.userId);
        if (requestId === this.sequence) this.member = data;
      } catch (failure) {
        if (requestId === this.sequence) this.error = failure.message;
      } finally { if (requestId === this.sequence) this.loading = false; }
    }
  }
};
</script>

<template>
  <div class="profile-page page-width">
    <div class="eyebrow">{{ $route.path === '/account' ? 'MY ACCOUNT' : 'MEMBER PROFILE' }}</div>
    <p v-if="loading" class="loading" role="status"><AppIcon name="spinner" />Loading member profile…</p>
    <div v-else-if="error" class="form-panel profile-error" role="alert"><div class="form-heading-icon"><AppIcon name="alert" /></div><h1>Unable to load this profile.</h1><p>{{ error }}</p><div class="error-actions"><button class="button" @click="load">Try again<AppIcon name="arrow" /></button><RouterLink class="quiet-link" to="/">Back to home</RouterLink></div></div>
    <template v-else-if="member">
      <p v-if="$route.path === '/account' && auth.notice" class="success-message" role="status">{{ auth.notice }}</p>
      <div class="profile-heading"><div class="profile-identity"><div class="avatar" aria-hidden="true">{{ member.first_name.slice(0, 1) }}{{ member.last_name.slice(0, 1) }}</div><div><h1>{{ member.first_name }} {{ member.last_name }}</h1><p class="muted">Member #{{ member.user_id }}</p></div></div><div class="profile-caption">Your interests.<br>Your next possibilities.</div></div>
      <div class="activity-grid">
        <section v-for="group in groups" :key="group.key" class="activity-panel" :aria-labelledby="`${group.key}-heading`">
          <h2 :id="`${group.key}-heading`"><span class="activity-title"><AppIcon :name="group.icon" />{{ group.title }}</span><span class="count">{{ member[group.key].length }}</span></h2>
          <div v-if="!member[group.key].length" class="empty-state"><AppIcon :name="group.icon" /><h3>{{ group.key === 'auctions_ended' ? 'A fresh start.' : 'Your next upgrade awaits.' }}</h3><p>{{ group.empty }}</p></div>
          <ul v-else class="auction-list"><li v-for="item in member[group.key]" :key="item.item_id"><RouterLink :to="`/item/${item.item_id}`" :aria-label="`View ${item.name}`"><ProductPhoto :item="item" /></RouterLink><h3><RouterLink :to="`/item/${item.item_id}`">{{ item.name }}</RouterLink></h3><p>{{ item.description }}</p><small>{{ group.key === 'auctions_ended' ? 'Ended' : 'Ends' }} {{ formatDate(item.end_date) }}</small><small>Seller: {{ item.first_name }} {{ item.last_name }} · Item #{{ item.item_id }}</small></li></ul>
        </section>
      </div>
    </template>
  </div>
</template>
