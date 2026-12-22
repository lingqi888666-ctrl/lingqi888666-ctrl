<script>
import photos from '../data/gear-photos.json';
import AppIcon from './AppIcon.vue';
import { baseURL } from '../services/api.js';
export default {
  components: { AppIcon },
  props: { item: { type: Object, required: true }, credits: Boolean, eager: Boolean },
  data: () => ({ failed: false }),
  computed: { photo() {
    return /^\/item\/[1-9]\d*\/image$/.test(this.item.image_url || '') ? { src: baseURL + this.item.image_url, alt: `${this.item.name} — seller product photo`, kind: 'seller' } : photos[this.item.name] || null;
  } },
  watch: { 'item.name': function () { this.failed = false; }, 'item.image_url': function () { this.failed = false; } }
};
</script>
<template>
  <figure class="product-photo">
    <div class="product-photo-frame">
      <img v-if="photo && !failed" :src="photo.src" :alt="photo.alt" width="700" height="525" :loading="eager ? 'eager' : 'lazy'" decoding="async" @error="failed = true">
      <div v-else class="photo-placeholder"><AppIcon name="box" /><span>{{ failed ? 'Photo unavailable' : 'Seller photo not provided' }}</span></div>
    </div>
    <figcaption v-if="credits && photo?.kind === 'seller'" class="photo-credit">Photo supplied by the seller. Check the description and ask about condition before bidding.</figcaption>
    <figcaption v-else-if="credits && photo" class="photo-credit"><a :href="photo.source" target="_blank" rel="noopener noreferrer">{{ photo.kind === 'official' ? 'Product imagery' : 'Reference photo' }} · {{ photo.author }}</a><template v-if="photo.kind !== 'official'"> · <a :href="photo.licenseUrl || photo.source" target="_blank" rel="noopener noreferrer">{{ photo.license }}</a></template><span>Reference image of the model. See the seller’s description for condition and included accessories.</span></figcaption>
  </figure>
</template>
