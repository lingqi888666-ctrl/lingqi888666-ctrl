<script>
import { drafts, refreshDrafts, removeDraft } from '../services/drafts.js';
import { formatDate } from '../utils/format.js';
export default {
  data: () => ({ drafts, deleting: null, error: '', notice: '' }),
  created() { refreshDrafts(); },
  methods: {
    formatDate, refreshDrafts,
    remove() {
      this.error = ''; this.notice = '';
      try { removeDraft(this.deleting.id, this.deleting.revision); this.notice = 'Draft deleted.'; this.deleting = null; }
      catch (error) { this.error = error.message; }
    }
  }
};
</script>
<template>
  <div class="auction-page page-width drafts-page"><div class="section-heading"><div><div class="eyebrow">YOUR NEXT LISTING</div><h1>Local drafts.</h1></div><RouterLink class="button" to="/sell">New listing</RouterLink></div>
    <p class="muted">Saved in this browser only. Drafts are not live auctions. Sign in to continue editing and create an auction.</p>
    <p v-if="notice" role="status" class="success-message">{{ notice }}</p><p v-if="error" role="alert" class="error-message">{{ error }}</p>
    <div v-if="drafts.error" role="alert" class="error-message"><p>{{ drafts.error }}</p><button class="text-button" @click="refreshDrafts">Retry saved drafts</button></div>
    <section v-if="deleting" class="form-panel draft-confirm" aria-labelledby="delete-draft-heading"><h2 id="delete-draft-heading">Delete this local draft?</h2><p>{{ deleting.form.name || 'Untitled draft' }} will be removed from this browser.</p><div class="form-actions"><button class="button danger" @click="remove">Confirm delete</button><button class="button secondary" @click="deleting = null">Keep draft</button></div></section>
    <p v-if="!drafts.error && !drafts.entries.length" class="empty-state" role="status">No drafts yet. Save an unfinished listing from the selling form.</p>
    <div v-else class="draft-grid"><article v-for="draft in drafts.entries" :key="draft.id" class="form-panel draft-card"><div class="eyebrow">LOCAL DRAFT</div><h2>{{ draft.form.name || 'Untitled draft' }}</h2><p class="draft-description">{{ draft.form.description || 'No description yet.' }}</p><p class="muted">Updated {{ formatDate(draft.updated_at) }}</p><div class="form-actions"><RouterLink class="button secondary" :to="{ path: '/sell', query: { draft: draft.id } }">Edit draft</RouterLink><button class="text-button" :aria-label="`Delete ${draft.form.name || 'untitled draft'}`" @click="deleting = draft; error = ''; notice = ''">Delete draft</button></div></article></div>
  </div>
</template>
