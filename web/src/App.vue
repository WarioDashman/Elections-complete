<script setup lang="ts">
import FooterComponent from './components/Layout/FooterComponent.vue';
import NavBarComponent from './components/Layout/NavBarComponent.vue';
</script>

<template>
  <nav-bar-component />
  <router-view />
  <footer-component />
</template>

<style scoped>
header {
    line-height: 1.5;
}

.logo {
    display: block;
    margin: 0 auto 2rem;
}
</style>
