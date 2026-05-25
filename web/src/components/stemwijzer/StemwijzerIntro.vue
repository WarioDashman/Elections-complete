<script setup lang="ts">
defineProps<{
  loading: boolean
  error: string
}>()

defineEmits<{
  start: []
}>()
</script>

<template>
  <div class="max-w-2xl mx-auto">
    <div class="bg-[var(--surface-card)] border border-[var(--color-border)] rounded-xl p-8 shadow-sm">
      <h2 class="text-xl font-semibold text-[var(--color-heading)] m-0 mb-3">Hoe werkt het?</h2>
      <p class="text-[var(--color-text-muted)] leading-relaxed m-0 mb-6">
        Beantwoord de stellingen en ontdek welke partij het beste bij jou past.
        Je kunt het eens of oneens zijn met een stelling, of hem overslaan.
      </p>
      <button
        class="px-6 py-2.5 bg-[var(--primary)] text-white text-sm font-medium rounded-lg
               hover:bg-[#1d4a80] transition-colors disabled:opacity-50 cursor-pointer"
        :disabled="loading"
        @click="$emit('start')"
      >
        {{ loading ? 'Laden…' : 'Start de stemwijzer' }}
      </button>
      <p v-if="error" class="mt-4 text-red-600 text-sm m-0">{{ error }}</p>
    </div>
  </div>
</template>
