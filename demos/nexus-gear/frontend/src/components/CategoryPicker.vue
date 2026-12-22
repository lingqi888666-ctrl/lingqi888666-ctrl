<script>
import { categories } from '../services/coreService.js';
export default {
  props: { modelValue: { type: Array, default: () => [] }, disabled: Boolean },
  emits: ['update:modelValue'],
  data: () => ({ choices: [], loading: false, error: '', active: true }),
  created() { this.load(); },
  beforeUnmount() { this.active = false; },
  methods: {
    async load() {
      this.loading = true; this.error = '';
      try { const rows = await categories(); if (this.active) this.choices = rows; }
      catch (error) { if (this.active) this.error = error.message; }
      finally { if (this.active) this.loading = false; }
    },
    toggle(id, checked) { this.$emit('update:modelValue', checked ? [...this.modelValue, id] : this.modelValue.filter(value => value !== id)); }
  }
};
</script>
<template>
  <fieldset class="category-picker" :disabled="disabled"><legend>Categories <span class="muted">(optional)</span></legend>
    <p class="muted">Choose all that apply. These categories are stored with your auction.</p>
    <p v-if="loading" role="status">Loading categories…</p>
    <div v-else-if="error" role="alert"><p class="error-message">{{ error }} You can save a draft or create without categories.</p><button type="button" class="text-button" @click="load">Retry categories</button></div>
    <div v-else class="category-options"><label v-for="choice in choices" :key="choice.category_id"><input type="checkbox" :checked="modelValue.includes(choice.category_id)" @change="toggle(choice.category_id, $event.target.checked)">{{ choice.name }}</label></div>
  </fieldset>
</template>
