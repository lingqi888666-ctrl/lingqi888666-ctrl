<script>
import { watchlist, toggleWatchlist } from '../services/watchlist.js';
import AppIcon from './AppIcon.vue';
export default {
  components: { AppIcon },
  props: { item: { type: Object, required: true }, compact: Boolean },
  data: () => ({ watchlist }),
  computed: { saved() { return watchlist.ids.includes(this.item.item_id); } },
  methods: { toggleWatchlist }
};
</script>
<template>
  <button class="watch-button" :class="{ saved, compact }" :aria-pressed="saved" :aria-label="`${saved ? 'Remove' : 'Save'} ${item.name} ${saved ? 'from' : 'to'} watchlist`" @click="toggleWatchlist(item.item_id)"><AppIcon name="bookmark" /><span v-if="!compact">{{ saved ? 'Saved to watchlist' : 'Save lot' }}</span></button>
</template>
