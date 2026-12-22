<script>
import { useId } from 'vue';

// Different edge contours keep the material consistent without repeating one motif.
const contours = [
  ['M645-60C415 115 665 280 538 480S375 710 525 960', 'M-55 100C125 205-45 390 48 560S125 805-35 950'],
  ['M-80-70C240 95-75 295 92 460S155 760-65 960', 'M660 80C465 230 680 385 545 590S435 835 650 960'],
  ['M680 160C350-40 255 155 460 295S690 550 505 735S325 820 390 980', 'M-65 310C165 450-65 705 110 965'],
  ['M-90 140C145-75 355 130 160 315S-80 625 100 815S290 890 245 990', 'M675-45C480 165 620 295 555 465'],
  ['M655-70C360 65 690 235 490 405S535 630 650 780', 'M-80 700C110 440 235 640 145 795S175 965 380 985'],
  ['M-80-60C160 100-25 225 85 405S235 490 100 665S90 865 255 970', 'M690 460C405 340 390 590 535 695S590 850 470 985']
];
export default {
  props: { seed: { type: Number, required: true } },
  setup() { return { materialId: 'liquid-' + useId() }; },
  computed: {
    paths() { return contours[((this.seed - 1) % contours.length + contours.length) % contours.length]; }
  }
};
</script>
<template>
  <svg class="liquid-glass-light" viewBox="0 0 600 900" preserveAspectRatio="none" aria-hidden="true" focusable="false">
    <defs>
      <linearGradient :id="materialId + '-light'" x1=".2" y1="0" x2=".8" y2="1" gradientUnits="objectBoundingBox">
        <stop stop-color="#15C9F4" stop-opacity=".5" /><stop offset=".28" stop-color="#20BDF5" stop-opacity=".95" />
        <stop offset=".53" stop-color="#5472FA" stop-opacity=".55" /><stop offset=".78" stop-color="#A04FF4" stop-opacity=".9" /><stop offset="1" stop-color="#DE48C8" stop-opacity=".45" />
      </linearGradient>
    </defs>
    <g v-for="(path, index) in paths" :key="index" :opacity="index ? .6 : 1" :stroke="`url(#${materialId}-light)`" fill="none">
      <path v-for="(band, index) in [[36, .035], [24, .05], [15, .07], [8, .12], [4, .22], [1.6, .65], [.7, .8]]" :key="index" :d="path" :stroke-width="band[0]" :opacity="band[1]" />
    </g>
  </svg>
</template>
