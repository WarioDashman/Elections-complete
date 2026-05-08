<script setup lang="ts">
import type { PartyMatchResult } from '@/services/votingGuideService'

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
      <h2 class="text-2xl font-bold text-[#111827] m-0">Jouw resultaten</h2>
      <p class="text-[#6b7280] mt-1 m-0">
        Op basis van jouw antwoorden passen de partijen als volgt bij jou:
      </p>
    </div>

    <p v-if="loadingResults" class="text-[#6b7280]">Resultaten berekenen…</p>

    <div v-else class="bg-white border border-[#e5e7eb] rounded-xl shadow-sm overflow-hidden mb-6">
      <div
        v-for="(result, i) in results"
        :key="result.partyName"
        class="flex items-center gap-4 px-6 py-4"
        :class="i !== results.length - 1 ? 'border-b border-[#f3f4f6]' : ''"
      >
        <span class="w-8 text-sm font-bold text-[#9ca3af] shrink-0">{{ i + 1 }}</span>
        <span class="w-44 font-semibold text-sm text-[#111827] shrink-0">{{ result.partyName }}</span>
        <div class="flex-1 bg-[#f3f4f6] rounded-full h-2.5 overflow-hidden">
          <div
            class="h-full bg-[#15365F] rounded-full transition-[width] duration-500"
            :style="{ width: result.matchPercentage + '%' }"
          />
        </div>
        <span class="w-12 text-right text-sm font-semibold text-[#111827] shrink-0">
          {{ result.matchPercentage }}%
        </span>
      </div>
    </div>

    <button
      class="px-6 py-2.5 bg-white text-[#6b7280] text-sm font-medium rounded-lg border border-[#e5e7eb]
             hover:bg-[#f9fafb] hover:text-[#111827] transition-colors cursor-pointer"
      @click="$emit('restart')"
    >
      Opnieuw starten
    </button>
  </div>
</template>
