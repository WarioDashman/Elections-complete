<script setup lang="ts">
defineProps<{
  name: string
  logoUrl: string
}>()

const onLogoError = (event: Event) => {
  ;(event.target as HTMLImageElement).src = '/favicon.ico'
}
</script>

<template>
  <div class="card">
    <div class="logoWrap">
      <img class="logo" :src="logoUrl" :alt="name" @error="onLogoError" />
    </div>

    <!-- standaard: alleen de naam tonen -->
    <slot>
      <div class="name">{{ name }}</div>
    </slot>
  </div>
</template>

<style scoped>
.card {
  display: grid;
  gap: 6px;
  padding: 10px;
  border: 1px solid #c7cbd1;
  background: #f6f7f9;
}

.logoWrap {
  min-height: 100px;
  min-width: 50px;
  display: grid;
  place-items: center;
  background: #fff;
}

.logo {
  max-width: 70%;
  max-height: 70%;
  object-fit: contain;
}

.name {
  margin-top: 4px;
  text-align: center;
  font-weight: 600;
  font-size: 0.95rem;
  line-height: 1.2;
}
</style>
