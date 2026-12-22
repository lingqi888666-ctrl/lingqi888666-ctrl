<script>
import { auth } from '../services/session.js';
import { createItem } from '../services/coreService.js';
import { validateItem, itemPayload } from '../utils/validation.js';
import CategoryPicker from '../components/CategoryPicker.vue';
import { drafts, refreshDrafts, saveDraft, removeDraft } from '../services/drafts.js';
import { draftForm } from '../utils/drafts.js';
import EndDateInput from '../components/EndDateInput.vue';
import ImagePicker from '../components/ImagePicker.vue';
import { request } from '../services/api.js';
export default {
  components: { CategoryPicker, EndDateInput, ImagePicker },
  data: () => ({ form: draftForm(), errors: {}, error: '', busy: false, imageBusy: false, preparedImage: null, draftId: null, draftRevision: null, notice: '', draftError: '' }),
  watch: { '$route.query.draft': { immediate: true, handler: 'openDraft' } },
  methods: {
    openDraft(id) {
      this.draftError = ''; this.notice = ''; this.error = ''; this.errors = {};
      if (!id) { this.form = draftForm(); this.draftId = null; this.draftRevision = null; return; }
      refreshDrafts();
      const entry = drafts.entries.find(entry => entry.id === id);
      if (drafts.error || !entry) { this.draftError = drafts.error || 'This draft no longer exists. Your form has not been submitted.'; return; }
      this.form = draftForm(entry.form); this.draftId = entry.id; this.draftRevision = entry.revision;
      this.notice = 'Editing a local draft. Save changes or create the auction when ready.';
    },
    async save(asNew = false) {
      if (this.busy || this.imageBusy) return;
      this.draftError = ''; this.notice = '';
      try {
        const entry = saveDraft(this.form, asNew ? null : this.draftId, this.draftRevision);
        this.draftId = entry.id; this.draftRevision = entry.revision;
        await this.$router.replace({ path: '/sell', query: { draft: entry.id } });
        this.notice = 'Draft saved in this browser. It has not been sent to the auction API.';
      } catch (error) { this.draftError = error.message; }
    },
    async submit() {
      if (this.busy || this.imageBusy) return;
      this.errors = validateItem(this.form);
      if (!this.form.image_data) this.errors['product-image'] = 'Choose a product photo before creating your auction.';
      this.error = '';
      if (Object.keys(this.errors).length) {
        const first = Object.keys(this.errors)[0];
        document.getElementById(first === 'product-image' ? 'choose-product-photo' : first)?.focus();
        return;
      }
      this.busy = true;
      try {
        if (this.preparedImage?.data !== this.form.image_data) {
          const bytes = Uint8Array.from(atob(this.form.image_data.split(',')[1]), char => char.charCodeAt(0));
          const uploaded = await request('/images', { method: 'POST', body: bytes, raw: true, contentType: 'image/jpeg', authenticated: true });
          this.preparedImage = { data: this.form.image_data, id: uploaded.image_id };
        }
        const result = await createItem({ ...itemPayload(this.form), image_id: this.preparedImage.id });
        auth.notice = 'Your auction has been created successfully.';
        if (this.draftId) {
          try { removeDraft(this.draftId, this.draftRevision); }
          catch { auth.notice += ' The saved draft could not be removed. Review Local drafts before creating it again.'; }
        }
        await this.$router.push(`/item/${result.item_id}`);
      } catch (error) { this.error = error.message; }
      finally { this.busy = false; }
    }
  }
};
</script>
<template>
  <div class="auction-page page-width">
    <div class="eyebrow">PASS ON THE PERFORMANCE</div><h1>Create an auction.</h1><RouterLink class="quiet-link drafts-link" to="/drafts">View local drafts</RouterLink>
    <div class="sell-layout"><section class="form-panel sell-panel"><p class="muted">A title, description, product photo, starting bid and end time are required to publish. Categories are optional. Choose the end time in your local timezone.</p>
      <p v-if="error" class="error-message" role="alert">{{ error }}</p>
      <p v-if="notice" class="success-message" role="status">{{ notice }}</p><p v-if="draftError" class="error-message" role="alert">{{ draftError }}</p>
      <form class="sell-form" novalidate :aria-busy="busy" @submit.prevent="submit">
        <fieldset><legend>Item information</legend>
        <div class="field"><label for="name">Auction title</label><input id="name" v-model="form.name" required :disabled="busy" :aria-invalid="Boolean(errors.name)" :aria-describedby="errors.name ? 'name-error' : undefined"><p v-if="errors.name" id="name-error" class="field-error">{{ errors.name }}</p></div>
        <div class="field"><label for="description">Description</label><textarea id="description" v-model="form.description" rows="5" required :disabled="busy" :aria-invalid="Boolean(errors.description)" :aria-describedby="errors.description ? 'description-error' : undefined"></textarea><p v-if="errors.description" id="description-error" class="field-error">{{ errors.description }}</p></div>
        <ImagePicker v-model="form.image_data" :disabled="busy" :invalid="Boolean(errors['product-image'])" @busy="imageBusy = $event" /><p v-if="errors['product-image']" id="image-error" class="field-error">{{ errors['product-image'] }}</p>
        </fieldset>
        <fieldset><legend>Auction information</legend><div class="auction-input-grid">
        <div class="field"><label for="starting_bid">Starting bid</label><input id="starting_bid" v-model="form.starting_bid" type="number" min="0" step="1" required :disabled="busy" :aria-invalid="Boolean(errors.starting_bid)" :aria-describedby="errors.starting_bid ? 'starting-bid-error' : undefined"><p v-if="errors.starting_bid" id="starting-bid-error" class="field-error">{{ errors.starting_bid }}</p></div>
        <div class="field"><EndDateInput v-model="form.end_date" :disabled="busy" :invalid="Boolean(errors.end_date)" /><p v-if="errors.end_date" id="end-date-error" class="field-error">{{ errors.end_date }}</p></div>
        </div></fieldset>
        <CategoryPicker v-model="form.category_ids" :disabled="busy" />
        <div class="form-actions"><button class="button" :disabled="busy || imageBusy">{{ busy ? 'Creating…' : imageBusy ? 'Preparing photo…' : 'Create auction' }}</button><button type="button" class="button secondary" :disabled="busy || imageBusy" @click="save()">Save draft</button><button v-if="draftError && draftId" type="button" class="text-button" :disabled="busy || imageBusy" @click="save(true)">Save as a new draft</button></div>
      </form>
    </section><aside class="seller-guide"><div class="eyebrow">A BETTER LISTING</div><h2>Great gear deserves<br>a clear introduction.</h2><ol><li><h3>Be specific.</h3><p>Include the manufacturer, model and important specifications in your title.</p></li><li><h3>Describe the details.</h3><p>Tell bidders about condition, compatibility and the accessories included.</p></li><li><h3>Set the terms.</h3><p>Choose your starting bid and ending time. You can answer buyers’ questions after publishing.</p></li></ol></aside></div>
  </div>
</template>
