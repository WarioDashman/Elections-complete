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
  <div class="grid gap-1.5 p-2.5 border border-[#c7cbd1] bg-[#f6f7f9]">
    <div class="min-h-[100px] min-w-[50px] grid place-items-center bg-white">
      <img class="max-w-[70%] max-h-[70px] object-contain" :src="logoUrl" :alt="name" @error="onLogoError" />
    </div>

    <slot>
      <div class="mt-1 text-center font-semibold text-[0.95rem] leading-tight">{{ name }}</div>
    </slot>
  </div>
</template>
