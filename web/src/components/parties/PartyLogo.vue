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
  <div class="flex items-center justify-center bg-white w-full h-full">
    <img
      class="max-w-[75%] max-h-[75%] object-contain"
      :src="logoUrl"
      :alt="name"
      @error="onLogoError"
    />
  </div>
</template>
