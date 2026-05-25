<script setup lang="ts">
import LoadingComponent from '@/components/LoadingComponent.vue'
import { lrgenToPercent } from '@/services/chesService'
import { imageProxyUrl } from '@/utils/formatters'
import type { Party, ChesParty } from '@/types'

defineProps<{
  party:       Party
  ches:        ChesParty | null
  color:       string
  seats:       number | null
  wikiExtract: string | undefined
  loadingWiki: boolean
}>()

const emit = defineEmits<{ remove: [] }>()
</script>

<template>
  <div
    class="rounded-2xl p-5 text-white flex flex-col gap-2"
    :style="{ backgroundColor: color }"
  >
    <!-- Name + logo + remove -->
    <div class="flex items-start justify-between gap-2">
      <div class="flex items-center gap-3 min-w-0">
        <div
          v-if="party.logoUrl"
          class="w-10 h-10 shrink-0 rounded-lg bg-[var(--surface-card)] p-1 flex items-center justify-center"
        >
          <img :src="imageProxyUrl(party.logoUrl)!" :alt="party.name" class="max-w-full max-h-full object-contain" />
        </div>
        <div class="min-w-0">
          <h2 class="text-base font-bold leading-tight truncate">{{ party.name }}</h2>
          <p v-if="party.leader" class="text-xs opacity-70 truncate">{{ party.leader }}</p>
        </div>
      </div>
      <button
        @click.stop="emit('remove')"
        class="w-6 h-6 shrink-0 rounded-full bg-white/20 hover:bg-white/30 flex items-center justify-center text-xs transition-colors mt-0.5"
        title="Verwijder partij"
      >
        <i class="fas fa-xmark" />
      </button>
    </div>

    <!-- Seats -->
    <p class="text-xs font-semibold opacity-70 uppercase tracking-wider">
      {{ seats ?? '—' }} zetels
    </p>

    <!-- Links-rechts bar -->
    <div v-if="ches?.lrgen != null" class="mt-1">
      <div class="flex justify-between text-[10px] opacity-60 mb-0.5">
        <span>Links</span><span>Rechts</span>
      </div>
      <div class="h-1.5 rounded-full bg-white/20 relative overflow-hidden">
        <div
          class="absolute top-0 h-full w-2 rounded-full bg-[var(--surface-card)]"
          :style="{ left: `calc(${lrgenToPercent(ches!.lrgen!)}% - 4px)` }"
        />
      </div>
      <p class="text-[10px] opacity-50 mt-0.5 text-right">
        L/R {{ ches!.lrgen!.toFixed(1) }}/10 · CHES 2024
      </p>
    </div>

    <!-- Wikipedia extract -->
    <div class="mt-1 min-h-[56px]">
      <LoadingComponent v-if="loadingWiki" size="sm" message="" />
      <p v-else-if="wikiExtract" class="text-xs opacity-80 leading-relaxed">
        {{ wikiExtract }}
      </p>
      <p v-else class="text-xs opacity-40 italic">Geen samenvatting beschikbaar.</p>
    </div>

    <a
      v-if="party.websiteUrl"
      :href="party.websiteUrl"
      target="_blank"
      rel="noopener noreferrer"
      class="text-xs underline opacity-60 hover:opacity-100 mt-auto"
    >
      Website →
    </a>
  </div>
</template>
