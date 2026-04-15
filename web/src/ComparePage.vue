<script setup lang="ts">
import Elections from './components/Elections.vue';
import Parties from './components/Parties.vue';
import Candidates from './components/Candidates.vue';
import NavBarComponent from './components/NavBarComponent.vue';
import FooterComponent from './components/FooterComponent.vue';
</script>

<template>
  <NavBarComponent />
  <h1>Vergelijk Resultaten</h1>
  <br>
  <Elections />
  <Candidates />
  <Parties />
  <FooterComponent />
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
