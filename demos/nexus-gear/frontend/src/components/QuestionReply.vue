<script>
import { answerQuestion } from '../services/coreService.js';
import { validateMessage } from '../utils/validation.js';
export default {
  props: { question: { type: Object, required: true } },
  emits: ['answered'],
  data() { return { text: this.question.answer_text || '', fieldError: '', error: '', success: '', busy: false }; },
  watch: {
    'question.answer_text': function (value, previous) {
      if (!this.busy && this.text === (previous || '')) this.text = value || '';
    }
  },
  methods: {
    async submit() {
      if (this.busy) return;
      this.fieldError = validateMessage(this.text, 'an answer');
      this.error = '';
      this.success = '';
      if (this.fieldError) { this.$refs.answer.focus(); return; }
      this.busy = true;
      try {
        await answerQuestion(this.question.question_id, this.text);
        this.success = 'Your answer has been saved.';
        this.$emit('answered');
      } catch (error) { this.error = error.message; }
      finally { this.busy = false; }
    }
  }
};
</script>
<template>
  <form class="action-form reply-form" novalidate :aria-busy="busy" @submit.prevent="submit">
    <p v-if="error" class="error-message" role="alert">{{ error }}</p><p v-if="success" class="success-message" role="status">{{ success }}</p>
    <div class="field"><label :for="`answer-${question.question_id}`">{{ question.answer_text ? 'Edit your answer' : 'Your answer' }} to question #{{ question.question_id }}</label><textarea :id="`answer-${question.question_id}`" ref="answer" v-model="text" rows="3" required :disabled="busy" :aria-invalid="Boolean(fieldError)" :aria-describedby="fieldError ? `answer-error-${question.question_id}` : undefined" @input="fieldError = ''"></textarea><p v-if="fieldError" :id="`answer-error-${question.question_id}`" class="field-error">{{ fieldError }}</p></div>
    <button class="button secondary" :disabled="busy">{{ busy ? 'Saving answer…' : question.answer_text ? 'Update answer' : 'Save answer' }}</button>
  </form>
</template>
