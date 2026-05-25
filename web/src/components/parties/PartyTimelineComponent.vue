<script setup lang="ts">
import type { Party } from '@/types'

defineProps<{ party: Party; partyColor?: string }>()
</script>

<template>
  <div class="bg-[var(--surface-card)] rounded-2xl border border-[var(--color-border)] shadow-sm overflow-hidden">

    <!-- Header -->
    <div class="px-6 py-4 flex items-center gap-3">
      <div
        class="w-8 h-8 rounded-xl flex items-center justify-center text-white text-sm shrink-0"
        :style="{ backgroundColor: partyColor ?? 'var(--primary)' }"
      >
        <i class="fas fa-clock-rotate-left" />
      </div>
      <div>
        <h3 class="text-sm font-bold text-[var(--color-heading)]">Partijgeschiedenis</h3>
        <p class="text-xs text-[var(--color-text-muted)]">Historische achtergrond · Wikipedia</p>
      </div>
    </div>

    <div class="px-6 pb-6 flex flex-col gap-4">

      <!-- History text -->
      <div
        v-if="party.historyText"
        class="text-sm text-[var(--color-text)] leading-relaxed bg-[var(--surface)] rounded-xl px-4 py-3 border border-[var(--color-border)]"
      >
        {{ party.historyText }}
      </div>
      <div v-else class="text-sm text-[var(--color-text-muted)] italic">
        Geen historische tekst beschikbaar voor deze partij.
      </div>

      <!-- Wikipedia source link -->
      <div v-if="party.wikipediaUrl" class="pt-1">
        <a
          :href="party.wikipediaUrl"
          target="_blank"
          rel="noopener noreferrer"
          class="inline-flex items-center gap-1.5 text-xs text-[var(--primary-text)] hover:underline no-underline"
        >
          <i class="fas fa-arrow-up-right-from-square text-[10px]" />
          Lees meer op Wikipedia
        </a>
      </div>

    </div>
  </div>
</template>
