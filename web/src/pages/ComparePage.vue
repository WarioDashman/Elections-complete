<script setup lang="ts">

import NavBarComponent from '../components/NavBarComponent.vue';
import FooterComponent from '../components/FooterComponent.vue';
</script>

<template>
  <NavBarComponent />
  <header>Vergelijk Resultaten</header>
  <div class ="Selectboxes">
    <select>
      <option value="" disabled selected>Kies het jaar</option>
      <option value="2025">2025</option>
      <option value="2023">2023</option>
      <option value="2021">2021</option>
    </select>

    <select>
      <option value="" disabled selected>Wat wil je vergelijken?</option>
      <option value="dataset1">Kieskringen</option>
      <option value="dataset2">Gemeenten</option>
      <option value="dataset3">Stembureau's</option>
    </select>
  </div>

  <FooterComponent />
</template>

<style scoped>
header {
  display: flex;
  justify-content: center;
  font-size: 2rem;
  font-weight: bold;
  line-height: 1.5;
}

.Selectboxes {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 20px;
}

</style>
