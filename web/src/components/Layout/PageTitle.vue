<script setup lang="ts">
defineProps<{
  title: string
  subtitle?: string
}>()
</script>

<template>
  <header class="page-title">
    <h1 class="title">{{ title }}</h1>
    <p v-if="subtitle" class="subtitle">{{ subtitle }}</p>
  </header>
</template>

<style scoped>
.page-title {
  display: grid;
  gap: 8px;
}

.title {
  margin: 0;
  font-size: 40px;
  font-weight: 500;
}

.subtitle {
  margin: 0;
  font-size: 18px;
  color: #5b6472;
}
</style>
