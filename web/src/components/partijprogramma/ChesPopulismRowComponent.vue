<script setup lang="ts">
import { barPct, populismBadge } from '@/utils/formatters'
import type { Column } from '@/utils/formatters'

defineProps<{ columns: Column[] }>()
</script>

<template>
  <div class="bg-[var(--surface-card)] rounded-2xl border border-[var(--color-border)] shadow-sm overflow-hidden">
    <!-- Row header -->
    <div class="px-6 py-4 border-b border-[var(--color-border)] flex items-center gap-3">
      <div class="w-9 h-9 rounded-xl bg-[var(--primary)]/10 flex items-center justify-center">
        <i class="fas fa-bullhorn text-[var(--primary-text)] text-sm" />
      </div>
      <div>
        <h3 class="text-sm font-bold text-[var(--color-heading)] uppercase tracking-wider">
          Populisme &amp; Anti-establishment
        </h3>
        <p class="text-xs text-[var(--color-text-muted)] mt-0.5">
          Mate van anti-elite retoriek · CHES 2024 (antielite_salience, people_vs_elite)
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
          <!-- Anti-elite salience -->
          <div v-if="col.ches.antieliteSalience != null">
            <p class="text-[10px] text-[var(--color-text-muted)] uppercase tracking-wider mb-1">Anti-elite nadruk</p>
            <div class="flex items-center gap-2">
              <div class="flex-1 h-2 rounded-full bg-[var(--color-background-soft)] overflow-hidden">
                <div
                  class="h-full rounded-full"
                  :style="{
                    width: `${barPct(col.ches.antieliteSalience)}%`,
                    backgroundColor: populismBadge(col.ches.antieliteSalience).color,
                  }"
                />
              </div>
              <span class="text-xs font-bold text-[var(--primary-text)] shrink-0">
                {{ col.ches.antieliteSalience.toFixed(1) }}
              </span>
            </div>
            <span
              class="mt-1 inline-block text-[10px] font-bold px-2 py-0.5 rounded-full text-white"
              :style="{ backgroundColor: populismBadge(col.ches.antieliteSalience).color }"
            >
              {{ populismBadge(col.ches.antieliteSalience).label }}
            </span>
          </div>

          <!-- People vs elite -->
          <div v-if="col.ches.peopleVsElite != null" class="mt-1">
            <p class="text-[10px] text-[var(--color-text-muted)] uppercase tracking-wider mb-1">Volk vs elite</p>
            <div class="flex items-center gap-2">
              <div class="flex-1 h-2 rounded-full bg-[var(--color-background-soft)] overflow-hidden">
                <div
                  class="h-full rounded-full"
                  :style="{
                    width: `${barPct(col.ches.peopleVsElite)}%`,
                    backgroundColor: populismBadge(col.ches.peopleVsElite).color,
                  }"
                />
              </div>
              <span class="text-xs font-bold text-[var(--primary-text)] shrink-0">
                {{ col.ches.peopleVsElite.toFixed(1) }}
              </span>
            </div>
          </div>

          <p
            v-if="col.ches.antieliteSalience == null && col.ches.peopleVsElite == null"
            class="text-sm text-[var(--color-text-muted)] italic"
          >Geen data beschikbaar.</p>
        </template>

        <p v-else class="text-sm text-[var(--color-text-muted)] italic">Geen CHES-data beschikbaar.</p>
        <div class="h-0.5 w-8 rounded-full mt-auto" :style="{ backgroundColor: col.color }" />
      </div>
    </div>
  </div>
</template>
