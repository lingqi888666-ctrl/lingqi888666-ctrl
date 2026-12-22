<script>
const particles = Array.from({ length: 26 }, (_, index) => ({
  id: index,
  x: (index * 37 + 11) % 100,
  y: (index * 61 + 7) % 100,
  size: 1 + (index % 3),
  duration: 24 + (index * 7) % 27,
  delay: -((index * 11) % 39),
  tone: index % 9 === 0 ? 'violet' : index % 3 === 0 ? 'cyan' : 'white'
}));

export default {
  data: () => ({ particles, pointerFrame: 0, pointerX: 0, pointerY: 0 }),
  mounted() {
    window.addEventListener('pointermove', this.onPointerMove, { passive: true });
  },
  beforeUnmount() {
    window.removeEventListener('pointermove', this.onPointerMove);
    if (this.pointerFrame) cancelAnimationFrame(this.pointerFrame);
  },
  methods: {
    onPointerMove(event) {
      if (event.pointerType && event.pointerType !== 'mouse') return;
      this.pointerX = event.clientX;
      this.pointerY = event.clientY;
      if (this.pointerFrame) return;
      this.pointerFrame = requestAnimationFrame(() => {
        this.$refs.ambient?.style.setProperty('--pointer-x', `${this.pointerX}px`);
        this.$refs.ambient?.style.setProperty('--pointer-y', `${this.pointerY}px`);
        this.pointerFrame = 0;
      });
    }
  }
};
</script>

<template>
  <div ref="ambient" class="ambient-background" aria-hidden="true">
    <div class="ambient-base"></div>
    <div class="ambient-aurora">
      <span class="aurora-orb orb-cyan"></span>
      <span class="aurora-orb orb-blue"></span>
      <span class="aurora-orb orb-violet"></span>
    </div>
    <div class="ambient-side-grid"></div>
    <div class="ambient-particles">
      <i
        v-for="particle in particles"
        :key="particle.id"
        :class="`particle-${particle.tone}`"
        :style="{
          '--particle-x': `${particle.x}%`,
          '--particle-y': `${particle.y}%`,
          '--particle-size': `${particle.size}px`,
          '--particle-duration': `${particle.duration}s`,
          '--particle-delay': `${particle.delay}s`
        }"
      ></i>
    </div>
    <div class="ambient-cursor"></div>
    <div class="ambient-noise"></div>
  </div>
</template>

<style scoped>
.ambient-background {
  --pointer-x: 50vw;
  --pointer-y: 38vh;
  position: fixed;
  inset: 0;
  z-index: 0;
  overflow: hidden;
  pointer-events: none;
  background: #050710;
}
.ambient-base, .ambient-aurora, .ambient-particles, .ambient-cursor, .ambient-noise, .ambient-side-grid {
  position: absolute;
  inset: 0;
}
.ambient-base {
  background:
    radial-gradient(ellipse at 50% -10%, rgba(42, 94, 145, .11), transparent 52%),
    linear-gradient(135deg, #050711 0%, #070b16 35%, #090d18 65%, #050710 100%);
}
.ambient-aurora { filter: saturate(1.12); }
.aurora-orb {
  position: absolute;
  display: block;
  border-radius: 50%;
  filter: blur(145px);
  mix-blend-mode: screen;
  will-change: transform;
}
.orb-cyan {
  width: min(66vw, 980px);
  height: min(42vw, 640px);
  left: -22vw;
  top: -12vh;
  opacity: .13;
  background: #42dce7;
  animation: drift-cyan 22s ease-in-out infinite alternate;
}
.orb-blue {
  width: min(58vw, 850px);
  height: min(50vw, 760px);
  right: -24vw;
  top: 30vh;
  opacity: .085;
  background: #2764ff;
  animation: drift-blue 27s ease-in-out infinite alternate;
}
.orb-violet {
  width: min(48vw, 700px);
  height: min(42vw, 620px);
  left: 28vw;
  bottom: -29vh;
  opacity: .075;
  background: #705cff;
  animation: drift-violet 25s ease-in-out infinite alternate;
}
.ambient-side-grid {
  inset: 8vh -8vw auto;
  height: 92vh;
  opacity: .19;
  background-image:
    linear-gradient(rgba(84, 219, 229, .09) 1px, transparent 1px),
    linear-gradient(90deg, rgba(84, 219, 229, .07) 1px, transparent 1px);
  background-size: 68px 68px;
  transform: perspective(700px) rotateX(63deg) translateY(45vh) scale(1.35);
  transform-origin: 50% 100%;
  -webkit-mask-image: radial-gradient(ellipse at 50% 75%, #000 0%, rgba(0,0,0,.55) 35%, transparent 72%);
  mask-image: radial-gradient(ellipse at 50% 75%, #000 0%, rgba(0,0,0,.55) 35%, transparent 72%);
}
.ambient-particles i {
  position: absolute;
  left: var(--particle-x);
  top: var(--particle-y);
  width: var(--particle-size);
  height: var(--particle-size);
  border-radius: 50%;
  opacity: .15;
  background: #eef9ff;
  box-shadow: 0 0 7px currentColor;
  animation: particle-drift var(--particle-duration) linear var(--particle-delay) infinite;
}
.ambient-particles .particle-cyan { color: #5ce1e6; background: #5ce1e6; opacity: .23; }
.ambient-particles .particle-violet { color: #8b5cf6; background: #8b5cf6; opacity: .2; }
.ambient-cursor {
  background: radial-gradient(circle 520px at var(--pointer-x) var(--pointer-y), rgba(74, 220, 231, .075), rgba(39, 100, 255, .025) 42%, transparent 72%);
  transition: opacity .3s;
}
.ambient-noise {
  opacity: .024;
  mix-blend-mode: soft-light;
  background-image: url("data:image/svg+xml,%3Csvg viewBox='0 0 180 180' xmlns='http://www.w3.org/2000/svg'%3E%3Cfilter id='n'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='.86' numOctaves='3' stitchTiles='stitch'/%3E%3C/filter%3E%3Crect width='100%25' height='100%25' filter='url(%23n)' opacity='.8'/%3E%3C/svg%3E");
}
@keyframes drift-cyan {
  from { transform: translate3d(0, 0, 0) rotate(-4deg) scale(1); }
  to { transform: translate3d(28vw, 16vh, 0) rotate(7deg) scale(1.12); }
}
@keyframes drift-blue {
  from { transform: translate3d(0, -7vh, 0) scale(.94); }
  to { transform: translate3d(-24vw, 15vh, 0) scale(1.12); }
}
@keyframes drift-violet {
  from { transform: translate3d(-12vw, 0, 0) rotate(5deg); }
  to { transform: translate3d(20vw, -20vh, 0) rotate(-8deg) scale(1.08); }
}
@keyframes particle-drift {
  0% { transform: translate3d(0, 10vh, 0); opacity: 0; }
  12% { opacity: .2; }
  78% { opacity: .12; }
  100% { transform: translate3d(24px, -115vh, 0); opacity: 0; }
}
@media (max-width: 720px) {
  .aurora-orb { filter: blur(100px); }
  .orb-cyan { width: 92vw; height: 58vw; left: -42vw; opacity: .11; }
  .orb-blue { width: 86vw; height: 72vw; right: -52vw; opacity: .075; }
  .ambient-side-grid { opacity: .12; background-size: 54px 54px; }
  .ambient-cursor { display: none; }
  .ambient-particles i:nth-child(2n) { display: none; }
}
@media (hover: none) {
  .ambient-cursor { display: none; }
}
@media (prefers-reduced-motion: reduce) {
  .aurora-orb, .ambient-particles i { animation: none; }
  .ambient-cursor { display: none; }
}
</style>
