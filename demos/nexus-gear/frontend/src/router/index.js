import { createRouter, createWebHistory } from 'vue-router';
import { auth } from '../services/session.js';
import { loginRedirect } from '../utils/navigation.js';
import HomeView from '../views/HomeView.vue';
import AuthView from '../views/AuthView.vue';
import ProfileView from '../views/ProfileView.vue';
import NotFoundView from '../views/NotFoundView.vue';
import ItemView from '../views/ItemView.vue';
import SellView from '../views/SellView.vue';
import WatchlistView from '../views/WatchlistView.vue';
import DraftsView from '../views/DraftsView.vue';

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', component: HomeView, meta: { title: 'Welcome' } },
    { path: '/watchlist', component: WatchlistView, meta: { title: 'Watchlist' } },
    { path: '/drafts', component: DraftsView, meta: { title: 'Local drafts' } },
    { path: '/item/:id', component: ItemView, meta: { title: 'Auction details' } },
    { path: '/sell', component: SellView, meta: { title: 'Create auction', requiresAuth: true } },
    { path: '/register', component: AuthView, props: { register: true }, meta: { title: 'Create account' } },
    { path: '/login', component: AuthView, props: { register: false }, meta: { title: 'Sign in' } },
    { path: '/account', component: ProfileView, meta: { title: 'My account', requiresAuth: true } },
    { path: '/users/:userId', component: ProfileView, meta: { title: 'Member profile' } },
    { path: '/:pathMatch(.*)*', component: NotFoundView, meta: { title: 'Page not found' } }
  ],
  scrollBehavior(to) {
    if (!to.hash || (to.hash === '#bid-heading' && !document.getElementById('bid-heading'))) return { top: 0 };
    return { el: to.hash, top: 112, behavior: window.matchMedia('(prefers-reduced-motion: reduce)').matches ? 'auto' : 'smooth' };
  }
});
router.beforeEach(to => loginRedirect(to, auth.isAuthenticated));
router.afterEach(to => { document.title = `${to.meta.title} · NEXUS GEAR`; });
export default router;
