<script>
import AppIcon from './AppIcon.vue';
export default {
  components: { AppIcon },
  props: { modelValue: { type: String, default: '' }, disabled: Boolean, invalid: Boolean },
  emits: ['update:modelValue', 'busy'],
  data: () => ({ error: '', processing: false, sequence: 0 }),
  beforeUnmount() { this.sequence++; },
  methods: {
    openPicker() { if (!this.disabled && !this.processing) this.$refs.file.click(); },
    async choose(event) {
      const file = event.target.files?.[0]; if (!file) return;
      this.error = ''; const sequence = ++this.sequence;
      if (!['image/jpeg', 'image/png', 'image/webp'].includes(file.type) || file.size > 10 * 1024 * 1024) {
        this.error = 'Choose a JPEG, PNG or WebP image smaller than 10 MB.'; event.target.value = ''; return;
      }
      this.processing = true; this.$emit('busy', true);
      try {
        const url = URL.createObjectURL(file);
        const image = new Image();
        try { image.src = url; await image.decode(); } finally { URL.revokeObjectURL(url); }
        if (image.naturalWidth * image.naturalHeight > 80000000) throw new Error('Image dimensions are too large. Choose a smaller image.');
        const scale = Math.min(1, 1280 / Math.max(image.naturalWidth, image.naturalHeight));
        const canvas = document.createElement('canvas'); canvas.width = Math.max(1, Math.round(image.naturalWidth * scale)); canvas.height = Math.max(1, Math.round(image.naturalHeight * scale));
        const context = canvas.getContext('2d'); context.fillStyle = '#ffffff'; context.fillRect(0, 0, canvas.width, canvas.height); context.drawImage(image, 0, 0, canvas.width, canvas.height);
        let result;
        for (const quality of [.85, .7, .55, .4]) { result = canvas.toDataURL('image/jpeg', quality); if (result.length <= 350000) break; }
        if (result.length > 350000) throw new Error('This image is too detailed to save. Choose a smaller photo.');
        if (sequence === this.sequence) this.$emit('update:modelValue', result);
      } catch (error) { if (sequence === this.sequence) this.error = error.message || 'This image could not be read. Choose another photo.'; }
      finally { if (sequence === this.sequence) { this.processing = false; this.$emit('busy', false); } event.target.value = ''; }
    }
  }
};
</script>
<template>
  <div class="field image-picker">
    <div class="photo-field-heading"><span id="photo-label">Product photo</span><span class="photo-required">Required to publish</span></div>
    <input id="product-image" ref="file" type="file" accept="image/jpeg,image/png,image/webp" hidden tabindex="-1" :disabled="disabled || processing" aria-label="Product photo file" @change="choose">
    <div class="photo-upload" :class="{ 'has-photo': modelValue, 'is-invalid': invalid }" :aria-busy="processing">
      <div v-if="modelValue" class="photo-upload-preview"><img :src="modelValue" alt="Preview of your selected product photo"></div>
      <div v-else class="photo-upload-icon"><AppIcon name="upload" /></div>
      <div class="photo-upload-copy"><strong>{{ processing ? 'Preparing your photo…' : modelValue ? 'Your photo is ready.' : 'Show what makes it yours.' }}</strong><p id="image-help">{{ modelValue ? 'This photo will appear on your auction.' : 'Add a clear, real photo of your item.' }}</p><span>JPEG, PNG or WebP · Up to 10 MB</span></div>
      <div class="photo-upload-actions"><button id="choose-product-photo" type="button" class="button secondary" :disabled="disabled || processing" :aria-invalid="invalid" :aria-describedby="invalid ? 'image-error image-help' : 'image-help'" @click="openPicker"><AppIcon :name="processing ? 'spinner' : 'upload'" />{{ processing ? 'Preparing…' : modelValue ? 'Change photo' : 'Choose photo' }}</button><button v-if="modelValue" type="button" class="text-button" :disabled="disabled || processing" @click="$emit('update:modelValue', ''); error = ''">Remove photo</button></div>
    </div>
    <p class="field-hint">Photos are optimized automatically. You can save a draft before adding one.</p>
    <p v-if="error" class="error-message" role="alert">{{ error }}</p>
  </div>
</template>
