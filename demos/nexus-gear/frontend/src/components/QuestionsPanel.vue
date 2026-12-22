<script>
import { auth } from '../services/session.js';
import { questions, askQuestion } from '../services/coreService.js';
import { validateMessage } from '../utils/validation.js';
import QuestionReply from './QuestionReply.vue';
export default {
  components: { QuestionReply },
  props: { item: { type: Object, required: true } },
  data: () => ({ auth, entries: [], loading: false, loadError: '', sequence: 0,
    text: '', fieldError: '', error: '', success: '', busy: false }),
  computed: {
    isSeller() { return auth.session?.user_id === this.item.creator_id; },
    signIn() { return { path: '/login', query: { redirect: `/item/${this.item.item_id}` } }; }
  },
  watch: {
    'item.item_id': { immediate: true, handler: 'load' },
    'auth.session': function () { this.text = ''; this.fieldError = ''; this.error = ''; this.success = ''; }
  },
  beforeUnmount() { this.sequence++; },
  methods: {
    validateMessage,
    async load() {
      const sequence = ++this.sequence;
      this.loading = true;
      this.loadError = '';
      try {
        const entries = await questions(this.item.item_id);
        if (sequence === this.sequence) this.entries = entries;
      } catch (error) { if (sequence === this.sequence) this.loadError = error.message; }
      finally { if (sequence === this.sequence) this.loading = false; }
    },
    async submit() {
      if (this.busy || !auth.isAuthenticated || this.isSeller) return;
      this.fieldError = validateMessage(this.text, 'a question');
      this.error = '';
      this.success = '';
      if (this.fieldError) { this.$refs.question.focus(); return; }
      this.busy = true;
      try {
        await askQuestion(this.item.item_id, this.text);
        this.text = '';
        this.success = 'Your question has been posted.';
        await this.load();
      } catch (error) { this.error = error.message; }
      finally { this.busy = false; }
    }
  }
};
</script>
<template>
  <section class="auction-panel" aria-labelledby="questions-heading">
    <div class="section-heading"><h2 id="questions-heading">Questions &amp; answers.</h2><button class="text-button" :disabled="loading" @click="load">Refresh questions</button></div>
    <p v-if="loading" class="muted" role="status">Loading questions…</p>
    <div v-if="loadError" role="alert"><p class="error-message">{{ loadError }}</p><button class="button secondary" @click="load">Retry questions</button></div>
    <p v-else-if="!loading && !entries.length" class="muted">No questions yet.</p>
    <ul v-if="entries.length" class="questions-list"><li v-for="question in entries" :key="question.question_id">
      <h3>Question #{{ question.question_id }}</h3><p class="question-text">{{ question.question_text }}</p>
      <div v-if="question.answer_text" class="seller-answer"><span class="eyebrow">SELLER'S ANSWER</span><p>{{ question.answer_text }}</p></div><p v-else class="muted">Awaiting the seller’s answer.</p>
      <QuestionReply v-if="isSeller" :question="question" @answered="load" />
    </li></ul>
    <p v-if="!auth.isAuthenticated" class="muted action-note"><RouterLink class="quiet-link" :to="signIn">Sign in to ask a question</RouterLink>.</p>
    <p v-else-if="isSeller" class="muted action-note">You are the seller. Answer buyers’ questions above; you cannot ask a question on your own auction.</p>
    <form v-else class="action-form question-form" novalidate :aria-busy="busy" @submit.prevent="submit">
      <p v-if="error" class="error-message" role="alert">{{ error }}</p><p v-if="success" class="success-message" role="status">{{ success }}</p>
      <div class="field"><label for="question-text">Ask the seller a question</label><textarea id="question-text" ref="question" v-model="text" rows="3" required :disabled="busy" :aria-invalid="Boolean(fieldError)" :aria-describedby="fieldError ? 'question-error' : undefined" @input="fieldError = ''"></textarea><p v-if="fieldError" id="question-error" class="field-error">{{ fieldError }}</p></div>
      <button class="button" :disabled="busy">{{ busy ? 'Posting question…' : 'Ask question' }}</button>
    </form>
  </section>
</template>
