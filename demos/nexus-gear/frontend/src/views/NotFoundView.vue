<script>
import AppIcon from '../components/AppIcon.vue';
export default { components: { AppIcon } };
</script>
<template><section class="page-width not-found"><div class="form-heading-icon"><AppIcon name="compass" /></div><div class="eyebrow">PAGE NOT FOUND · 404</div><h1>Off the<br><em>flight path.</em></h1><p>This page could not be found. Let’s get you back on course.</p><RouterLink class="button" to="/">Back to home<AppIcon name="arrow" /></RouterLink></section></template>
