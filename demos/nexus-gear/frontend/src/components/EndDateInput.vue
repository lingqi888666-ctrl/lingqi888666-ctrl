<script>
export default {
  props: { modelValue: { type: String, default: '' }, disabled: Boolean, invalid: Boolean },
  emits: ['update:modelValue'],
  methods: {
    update(part, value) {
      const [date = '', time = ''] = this.modelValue.split('T');
      this.$emit('update:modelValue', part === 'date' ? `${value}T${time}` : `${date}T${value}`);
    }
  }
};
</script>
<template>
  <div class="end-date-input" lang="en"><div><label for="end_date">End date (YYYY-MM-DD)</label><input id="end_date" type="text" inputmode="numeric" placeholder="YYYY-MM-DD" maxlength="10" :value="modelValue.split('T')[0]" :disabled="disabled" :aria-invalid="invalid" :aria-describedby="invalid ? 'end-date-error' : 'date-time-help'" required @input="update('date', $event.target.value)"></div><div><label for="end_time">End time (24-hour)</label><input id="end_time" type="text" inputmode="numeric" placeholder="HH:mm" maxlength="5" :value="modelValue.split('T')[1] || ''" :disabled="disabled" :aria-invalid="invalid" :aria-describedby="invalid ? 'end-date-error' : 'date-time-help'" required @input="update('time', $event.target.value)"></div><p id="date-time-help" class="field-hint">For example: 2026-10-22 at 18:00. Uses your local timezone.</p></div>
</template>
