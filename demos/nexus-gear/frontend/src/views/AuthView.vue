<script>
import { auth } from '../services/session.js';
import * as service from '../services/authService.js';
import { validateAuth } from '../utils/validation.js';
import { safeReturnPath } from '../utils/navigation.js';
import AppIcon from '../components/AppIcon.vue';
import ProductPhoto from '../components/ProductPhoto.vue';
export default {
  components: { AppIcon, ProductPhoto },
  props: { register: Boolean },
  data: () => ({ auth, form: { first_name: '', last_name: '', email: '', password: '' },
    errors: {}, serverError: '', busy: false, showPassword: false }),
  computed: {
    fields() {
      return this.register ? [
        { name: 'first_name', label: 'First name', autocomplete: 'given-name' },
        { name: 'last_name', label: 'Last name', autocomplete: 'family-name' },
        { name: 'email', label: 'Email address', autocomplete: 'email' }
      ] : [{ name: 'email', label: 'Email address', autocomplete: 'username' }];
    },
    switchRoute() { return { path: this.register ? '/login' : '/register', query: this.$route.query }; }
  },
  methods: {
    async submit() {
      if (this.busy) return;
      this.errors = validateAuth(this.form, this.register);
      this.serverError = '';
      if (Object.keys(this.errors).length) {
        document.getElementById(Object.keys(this.errors)[0])?.focus();
        return;
      }
      this.busy = true;
      auth.notice = '';
      try {
        if (this.register) {
          const user = await service.register({ ...this.form });
          auth.notice = 'Your account is ready. Your member ID is ' + user.user_id + '. Sign in to continue.';
          await this.$router.push({ path: '/login', query: this.$route.query });
        } else {
          auth.setSession(await service.login({ email: this.form.email, password: this.form.password }));
          auth.notice = 'You have signed in successfully.';
          await this.$router.push(safeReturnPath(this.$route.query.redirect));
        }
      } catch (error) { this.serverError = error.message; }
      finally { this.busy = false; }
    }
  }
};
</script>

<template>
  <div class="auth-layout page-width">
    <aside class="auth-intro">
      <div class="eyebrow"><span class="eyebrow-line" aria-hidden="true"></span> BUILT FOR PLAYERS</div>
      <h1 v-if="register">Your setup.<br><em>Your next chapter.</em></h1>
      <h1 v-else>Welcome back.<br><em>Find your edge.</em></h1>
      <p>Join the marketplace for consoles, PC components and the gear that makes every session better.</p>
      <ProductPhoto class="auth-figure" :item="{ name: 'Sony DualSense Edge controller — Midnight Black' }" credits />
    </aside>
    <section class="form-panel" :aria-labelledby="register ? 'register-heading' : 'login-heading'">
      <div class="form-heading-icon"><AppIcon name="person" /></div>
      <h2 :id="register ? 'register-heading' : 'login-heading'">{{ register ? 'Create an account' : 'Sign in to NEXUS GEAR' }}</h2>
      <p class="muted">{{ register ? 'All fields are required.' : 'Enter your email and password to continue.' }}</p>
      <p v-if="auth.notice" class="success-message" role="status">{{ auth.notice }}</p>
      <p v-if="serverError" class="error-message" role="alert">{{ serverError }}</p>
      <form class="auth-form" novalidate :aria-busy="busy" @submit.prevent="submit">
        <div v-for="field in fields" :key="field.name" class="field">
          <label :for="field.name">{{ field.label }} <span class="required-text">(required)</span></label>
          <input :id="field.name" v-model="form[field.name]" :type="field.name === 'email' ? 'email' : 'text'" :autocomplete="field.autocomplete" :disabled="busy" required :aria-invalid="Boolean(errors[field.name])" :aria-describedby="errors[field.name] ? `${field.name}-error` : undefined" @input="delete errors[field.name]">
          <p v-if="errors[field.name]" :id="`${field.name}-error`" class="field-error">{{ errors[field.name] }}</p>
        </div>
        <div class="field">
          <label for="password">Password <span class="required-text">(required)</span></label>
          <div class="password-field" :class="{ invalid: errors.password }"><input id="password" v-model="form.password" :type="showPassword ? 'text' : 'password'" :autocomplete="register ? 'new-password' : 'current-password'" :disabled="busy" required :aria-invalid="Boolean(errors.password)" :aria-describedby="errors.password ? 'password-error' : register ? 'password-help' : undefined" @input="delete errors.password"><button class="password-toggle" type="button" :aria-label="showPassword ? 'Hide password' : 'Show password'" :aria-pressed="showPassword" :disabled="busy" @click="showPassword = !showPassword"><AppIcon :name="showPassword ? 'eyeOff' : 'eye'" /></button></div>
          <p v-if="errors.password" id="password-error" class="field-error">{{ errors.password }}</p>
          <p v-else-if="register" id="password-help" class="field-hint">8–30 characters, including uppercase, lowercase, a number and a symbol.</p>
        </div>
        <button class="button full" type="submit" :disabled="busy">{{ busy ? 'Please wait…' : register ? 'Create account' : 'Sign in' }}<AppIcon :name="busy ? 'spinner' : 'arrow'" /></button>
      </form>
      <p class="form-switch">{{ register ? 'Already a member?' : 'New to NEXUS GEAR?' }} <RouterLink :to="switchRoute">{{ register ? 'Sign in' : 'Create an account' }}</RouterLink></p>
    </section>
  </div>
</template>
