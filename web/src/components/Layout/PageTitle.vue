<script setup lang="ts">
defineProps<{
  title: string
  subtitle?: string
}>()
</script>

<template>
  <header class="grid gap-2 px-4 pt-6 pb-2">
    <h1 class="text-4xl font-medium m-0">{{ title }}</h1>
    <p v-if="subtitle" class="text-lg text-[#5b6472] m-0">{{ subtitle }}</p>
  </header>
</template>
