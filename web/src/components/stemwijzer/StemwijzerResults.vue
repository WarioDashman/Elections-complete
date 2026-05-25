<script setup lang="ts">
import type { PartyMatchResult } from '@/types'

defineProps<{
  results: PartyMatchResult[]
  loadingResults: boolean
}>()

defineEmits<{
  restart: []
}>()
</script>

<template>
  <div>
    <div class="mb-6">
      <h2 class="text-2xl font-bold text-[var(--color-heading)] m-0">Jouw resultaten</h2>
      <p class="text-[var(--color-text-muted)] mt-1 m-0">
        Op basis van jouw antwoorden passen de partijen als volgt bij jou:
      </p>
    </div>

    <p v-if="loadingResults" class="text-[var(--color-text-muted)]">Resultaten berekenen…</p>

    <div v-else class="bg-[var(--surface-card)] border border-[var(--color-border)] rounded-xl shadow-sm overflow-hidden mb-6">
      <div
        v-for="(result, i) in results"
        :key="result.partyName"
        class="flex items-center gap-4 px-6 py-4"
        :class="i !== results.length - 1 ? 'border-b border-[#f3f4f6]' : ''"
      >
        <span class="w-8 text-sm font-bold text-[var(--color-text-muted)] shrink-0">{{ i + 1 }}</span>
        <span class="w-44 font-semibold text-sm text-[var(--color-heading)] shrink-0">{{ result.partyName }}</span>
        <div class="flex-1 bg-[#f3f4f6] rounded-full h-2.5 overflow-hidden">
          <div
            class="h-full bg-[var(--primary)] rounded-full transition-[width] duration-500"
            :style="{ width: result.matchPercentage + '%' }"
          />
        </div>
        <span class="w-12 text-right text-sm font-semibold text-[var(--color-heading)] shrink-0">
          {{ result.matchPercentage }}%
        </span>
      </div>
    </div>

    <button
      class="px-6 py-2.5 bg-[var(--surface-card)] text-[var(--color-text-muted)] text-sm font-medium rounded-lg border border-[var(--color-border)]
             hover:bg-[#f9fafb] hover:text-[var(--color-heading)] transition-colors cursor-pointer"
      @click="$emit('restart')"
    >
      Opnieuw starten
    </button>
  </div>
</template>
