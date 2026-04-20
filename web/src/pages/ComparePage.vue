<script setup lang="ts">
import Parties from '../components/PartiesComponent.vue';
import Candidates from '../components/CandidatesComponent.vue';
import NavBarComponent from '../components/NavBarComponent.vue';
import FooterComponent from '../components/FooterComponent.vue';
</script>

<template>
  <NavBarComponent />
  <h1>Vergelijk Resultaten</h1>
  <br>
  <Candidates />
  <br>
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
