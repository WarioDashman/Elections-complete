<script setup lang="ts">
import { lrgenToPercent } from '@/services/chesService'
import { barPct, galtanBadge } from '@/utils/formatters'
import { POSITION_COLORS, POSITION_LABELS } from '@/utils/constants'
import type { Column } from '@/utils/formatters'

defineProps<{ columns: Column[] }>()
</script>

<template>
  <div class="bg-[var(--surface-card)] rounded-2xl border border-[var(--color-border)] shadow-sm overflow-hidden">
    <!-- Row header -->
    <div class="px-6 py-4 border-b border-[var(--color-border)] flex items-center gap-3">
      <div class="w-9 h-9 rounded-xl bg-[var(--primary)]/10 flex items-center justify-center">
        <i class="fas fa-scale-balanced text-[var(--primary-text)] text-sm" />
      </div>
      <div>
        <h3 class="text-sm font-bold text-[var(--color-heading)] uppercase tracking-wider">Politieke positie</h3>
        <p class="text-xs text-[var(--color-text-muted)] mt-0.5">
          Links-rechts (lrgen) en progressief-traditioneel (GAL-TAN) · CHES 2024
        </p>
      </div>
    </div>

    <!-- Columns -->
    <div
      class="grid divide-x divide-[var(--color-border)]"
      :style="{ gridTemplateColumns: `repeat(${columns.length}, minmax(0, 1fr))` }"
    >
      <div v-for="col in columns" :key="col.party.id" class="p-5 flex flex-col gap-3">
        <template v-if="col.ches">
          <!-- Position badge -->
          <span
            class="self-start text-[10px] font-bold px-2 py-0.5 rounded-full text-white"
            :style="{ backgroundColor: POSITION_COLORS[col.ches.position] ?? col.color }"
          >
            {{ POSITION_LABELS[col.ches.position] ?? col.ches.position }}
          </span>

          <!-- L/R bar -->
          <div>
            <div class="flex justify-between text-[10px] text-[var(--color-text-muted)] mb-1">
              <span>Links</span><span>Rechts</span>
            </div>
            <div class="h-2 rounded-full bg-gradient-to-r from-red-200 via-gray-100 to-indigo-200 relative">
              <div
                class="absolute top-1/2 -translate-y-1/2 w-3 h-3 rounded-full border-2 border-white shadow-md"
                :style="{
                  left: `calc(${lrgenToPercent(col.ches.lrgen ?? 5)}% - 6px)`,
                  backgroundColor: col.color,
                }"
              />
            </div>
            <p class="text-[10px] text-[var(--color-text-muted)] mt-0.5">
              {{ col.ches.lrgen?.toFixed(1) ?? '—' }} / 10
            </p>
          </div>

          <!-- GAL-TAN bar -->
          <div v-if="col.ches.galtan != null">
            <div class="flex justify-between text-[10px] text-[var(--color-text-muted)] mb-1">
              <span>Progressief</span><span>Traditioneel</span>
            </div>
            <div class="h-2 rounded-full bg-gradient-to-r from-green-200 via-gray-100 to-purple-200 relative">
              <div
                class="absolute top-1/2 -translate-y-1/2 w-3 h-3 rounded-full border-2 border-white shadow-md bg-gray-500"
                :style="{ left: `calc(${barPct(col.ches.galtan)}% - 6px)` }"
              />
            </div>
            <div class="flex items-center justify-between mt-0.5">
              <span
                class="text-[10px] font-semibold px-1.5 py-0.5 rounded text-white"
                :style="{ backgroundColor: galtanBadge(col.ches.galtan).color }"
              >{{ galtanBadge(col.ches.galtan).label }}</span>
              <span class="text-[10px] text-[var(--color-text-muted)]">{{ col.ches.galtan.toFixed(1) }}/10</span>
            </div>
          </div>
        </template>

        <p v-else class="text-sm text-[var(--color-text-muted)] italic">Geen CHES-data beschikbaar.</p>
        <div class="h-0.5 w-8 rounded-full mt-auto" :style="{ backgroundColor: col.color }" />
      </div>
    </div>
  </div>
</template>
