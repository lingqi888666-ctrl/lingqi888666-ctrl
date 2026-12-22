<script>
const paths = {
  upload: ['M12 16V3', 'm7 8 5-5 5 5', 'M4 15v5a1 1 0 0 0 1 1h14a1 1 0 0 0 1-1v-5'],
  bookmark: ['M6 3h12v18l-6-4-6 4V3Z'],
  arrow: ['M4 12h15', 'm13 6 6 6-6 6'],
  diagonal: ['M6 18 18 6', 'M6 6h12v12'],
  person: ['M16 7a4 4 0 1 1-8 0 4 4 0 0 1 8 0Z', 'M4 21v-2a8 8 0 0 1 16 0v2'],
  users: ['M15 7a3 3 0 1 1-6 0 3 3 0 0 1 6 0Z', 'M5 21v-2a7 7 0 0 1 14 0v2', 'M19 4a3 3 0 0 1 0 6', 'M22 20v-2a5 5 0 0 0-3-4'],
  eye: ['M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7S2 12 2 12Z', 'M15 12a3 3 0 1 1-6 0 3 3 0 0 1 6 0Z'],
  eyeOff: ['m3 3 18 18', 'M10.6 5.1 12 5c6.5 0 10 7 10 7a18.5 18.5 0 0 1-3.1 4.1', 'M6.1 6.1A20.4 20.4 0 0 0 2 12s3.5 7 10 7a11.5 11.5 0 0 0 5.9-1.9', 'M10 10a3 3 0 0 0 4 4'],
  box: ['m12 3 9 5-9 5-9-5 9-5Z', 'M3 8v9l9 5 9-5V8', 'M12 13v9', 'm7.5 5.5 9 5'],
  bid: ['m14 3 7 7-4 4-7-7 4-4Z', 'm4 13 7 7-3 3-7-7 3-3Z', 'm8 16 7-7', 'M13 21h9'],
  clock: ['M21 12a9 9 0 1 1-18 0 9 9 0 0 1 18 0Z', 'M12 7v5l3 2'],
  check: ['m5 12 4 4L19 6'],
  compass: ['M21 12a9 9 0 1 1-18 0 9 9 0 0 1 18 0Z', 'm16 8-3 5-5 3 3-5 5-3Z'],
  logout: ['M9 4H4v16h5', 'M9 12h12', 'm17 8 4 4-4 4'],
  alert: ['m12 3 10 18H2L12 3Z', 'M12 9v4', 'M12 17h.01'],
  spinner: ['M21 12a9 9 0 1 1-9-9'],
  search: ['M17 10a7 7 0 1 1-14 0 7 7 0 0 1 14 0Z', 'm15 15 6 6'],
  chip: ['M7 7h10v10H7z', 'M9 1v6M15 1v6M9 17v6M15 17v6M1 9h6M1 15h6M17 9h6M17 15h6'],
  headphones: ['M3 14v-2a9 9 0 0 1 18 0v2', 'M3 13h4v8H5a2 2 0 0 1-2-2v-6Z', 'M21 13h-4v8h2a2 2 0 0 0 2-2v-6Z'],
  monitor: ['M3 3h18v13H3z', 'M8 21h8M12 16v5'],
  controller: ['M7 7h10a4 4 0 0 1 4 3l1 7a2 2 0 0 1-3 2l-3-3H8l-3 3a2 2 0 0 1-3-2l1-7a4 4 0 0 1 4-3Z', 'M8 10v4M6 12h4M16 11h.01M18 13h.01'],
  keyboard: ['M2 5h20v14H2z', 'M6 9h.01M10 9h.01M14 9h.01M18 9h.01M6 13h.01M10 13h.01M14 13h4M6 16h12'],
  memory: ['M2 6h20v11H2z', 'M6 9v5M10 9v5M14 9v5M18 9v5M5 17v3M9 17v3M15 17v3M19 17v3'],
  storage: ['M5 3h14v18H5z', 'M9 7h6M9 11h6M9 17h.01'],
  mouse: ['M6 9a6 6 0 0 1 12 0v6a6 6 0 0 1-12 0V9Z', 'M12 3v7'],
  board: ['M3 3h18v18H3z', 'M7 7h7v7H7zM17 6v8M7 17h10'],
  microphone: ['M9 5a3 3 0 0 1 6 0v7a3 3 0 0 1-6 0V5Z', 'M5 10v2a7 7 0 0 0 14 0v-2M12 19v3M8 22h8'],
  menu: ['M4 6h16M4 12h16M4 18h16'],
  close: ['m6 6 12 12M18 6 6 18']
};
export default { props: { name: { type: String, required: true } }, computed: { strokes() { return paths[this.name] || paths.arrow; } } };
</script>

<template>
  <svg class="app-icon" :class="{ 'icon-spinning': name === 'spinner' }" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true" focusable="false">
    <path v-for="(path, index) in strokes" :key="index" :d="path" />
  </svg>
</template>
