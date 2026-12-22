<script>
import { auth } from './services/session.js';
import { logout } from './services/authService.js';
import { loginRedirect } from './utils/navigation.js';
import AppIcon from './components/AppIcon.vue';
import AmbientBackground from './components/AmbientBackground.vue';
import { watchlist } from './services/watchlist.js';
export default {
  components: { AppIcon, AmbientBackground },
  data: () => ({ auth, watchlist, signingOut: false, logoutError: '', menuOpen: false, scrolled: false }),
  mounted() { this.onScroll(); window.addEventListener('scroll', this.onScroll, { passive: true }); },
  beforeUnmount() { window.removeEventListener('scroll', this.onScroll); },
  watch: {
    '$route.fullPath': async function () {
      this.logoutError = '';
      this.menuOpen = false;
      await this.$nextTick();
      this.$refs.main?.focus();
    },
    'auth.isAuthenticated': function (value) {
      const redirect = loginRedirect(this.$route, value);
      if (redirect) this.$router.replace(redirect);
    }
  },
  methods: {
    onScroll() { this.scrolled = window.scrollY > 32; },
    async signOut() {
      if (this.signingOut) return;
      this.signingOut = true;
      this.logoutError = '';
      try {
        await logout();
        auth.clearSession();
        auth.notice = 'You have signed out successfully.';
        await this.$router.push('/login');
      } catch (error) {
        if (error.status === 401) { auth.notice = 'Your session has ended. Sign in again to continue.'; await this.$router.push('/login'); }
        else this.logoutError = error.message;
      }
      finally { this.signingOut = false; }
    }
  }
};
</script>

<template>
  <a class="skip-link" href="#main">Skip to content</a>
  <AmbientBackground />
  <header class="site-header" :class="{ scrolled }">
    <div class="header-inner">
      <RouterLink class="brand" to="/" aria-label="NEXUS GEAR home">
        <svg class="brand-mark" viewBox="0 0 40 40" fill="none" aria-hidden="true" focusable="false"><path d="M9 30V10l22 20V10M9 10l22 20" stroke="currentColor" stroke-width="1.8" /></svg>
        <span class="brand-wordmark">NEXUS <span>GEAR</span><small>GAMING HARDWARE AUCTIONS</small></span>
      </RouterLink>
      <button class="menu-toggle" aria-label="Toggle navigation" aria-controls="main-navigation" :aria-expanded="menuOpen" @click="menuOpen = !menuOpen"><AppIcon :name="menuOpen ? 'close' : 'menu'" /></button>
      <nav id="main-navigation" aria-label="Main navigation" :class="{ 'is-open': menuOpen }">
        <div class="nav-links"><RouterLink to="/">Auctions</RouterLink><RouterLink to="/#gear-shortcuts" active-class="" exact-active-class="" @click="menuOpen = false">Explore</RouterLink><RouterLink to="/sell">Sell</RouterLink><RouterLink to="/drafts">Drafts</RouterLink></div>
        <div class="nav-actions"><RouterLink class="nav-search" to="/#auction-search" aria-label="Search auctions" @click="menuOpen = false"><AppIcon name="search" /></RouterLink>
        <RouterLink class="nav-watchlist" to="/watchlist" :aria-label="`Watchlist, ${watchlist.ids.length} saved ${watchlist.ids.length === 1 ? 'lot' : 'lots'}`"><AppIcon name="bookmark" /><span>Watchlist</span><small v-if="watchlist.ids.length">{{ watchlist.ids.length }}</small></RouterLink>
        <template v-if="auth.isAuthenticated">
          <RouterLink to="/account">My account</RouterLink>
          <button class="button small secondary" :disabled="signingOut" @click="signOut">{{ signingOut ? 'Signing out…' : 'Sign out' }}<AppIcon :name="signingOut ? 'spinner' : 'logout'" /></button>
        </template>
        <template v-else>
          <RouterLink to="/login">Sign in</RouterLink>
        </template>
        </div>
      </nav>
    </div>
  </header>
  <div v-if="auth.storageWarning" class="global-message" role="status">{{ auth.storageWarning }}</div>
  <div v-if="logoutError" class="global-message error-message" role="alert">{{ logoutError }} Your sign-out has not completed. Try again.</div>
  <main id="main" ref="main" tabindex="-1"><RouterView :key="$route.path" /></main>
  <footer class="site-footer">
    <div class="footer-main"><div><span class="footer-brand">NEXUS GEAR</span><p>Exceptional hardware.<br>A new chapter of play.</p></div><div class="footer-links"><RouterLink to="/#browse-heading">Auctions</RouterLink><RouterLink to="/#gear-shortcuts">Explore</RouterLink><RouterLink to="/sell">Sell your gear</RouterLink><RouterLink to="/watchlist">Watchlist</RouterLink><RouterLink to="/account">My account</RouterLink></div><span class="footer-slogan">BID.<br>BUILD.<br>PLAY.</span></div>
    <div class="footer-bottom"><span>© {{ new Date().getFullYear() }} NEXUS GEAR</span><span>GAMING HARDWARE AUCTIONS</span></div>
  </footer>
</template>
