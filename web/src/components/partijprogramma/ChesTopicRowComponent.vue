<script setup lang="ts">
import { barPct } from '@/utils/formatters'
import type { Column, TopicRow } from '@/utils/formatters'
import type { ChesParty } from '@/types'

defineProps<{
  topic:   TopicRow
  columns: Column[]
}>()

function scoreOf(col: Column, key: keyof ChesParty): number | null {
  const v = col.ches?.[key]
  return typeof v === 'number' ? v : null
}
</script>

<template>
  <div class="bg-[var(--surface-card)] rounded-2xl border border-[var(--color-border)] shadow-sm overflow-hidden">
    <!-- Row header -->
    <div class="px-6 py-4 border-b border-[var(--color-border)] flex items-center gap-3">
      <div class="w-9 h-9 rounded-xl bg-[var(--primary)]/10 flex items-center justify-center">
        <i :class="[topic.icon, 'text-[var(--primary-text)] text-sm']" />
      </div>
      <div>
        <h3 class="text-sm font-bold text-[var(--color-heading)] uppercase tracking-wider">{{ topic.label }}</h3>
        <p class="text-xs text-[var(--color-text-muted)] mt-0.5">{{ topic.description }}</p>
      </div>
    </div>

    <!-- Columns -->
    <div
      class="grid divide-x divide-[var(--color-border)]"
      :style="{ gridTemplateColumns: `repeat(${columns.length}, minmax(0, 1fr))` }"
    >
      <div v-for="col in columns" :key="col.party.id" class="p-5 flex flex-col gap-3">
        <template v-if="scoreOf(col, topic.scoreKey) != null">
          <div class="flex items-center justify-between">
            <span
              class="text-[10px] font-bold px-2 py-0.5 rounded-full text-white"
              :style="{ backgroundColor: topic.getBadge(scoreOf(col, topic.scoreKey)!).color }"
            >
              {{ topic.getBadge(scoreOf(col, topic.scoreKey)!).label }}
            </span>
            <span class="text-sm font-bold text-[var(--primary-text)]">
              {{ scoreOf(col, topic.scoreKey)!.toFixed(1) }}/{{ topic.maxDisplay ?? topic.max ?? 10 }}
            </span>
          </div>

          <!-- Bar -->
          <div class="h-2 rounded-full bg-[var(--color-background-soft)] overflow-hidden">
            <div
              class="h-full rounded-full transition-all"
              :style="{
                width: `${barPct(scoreOf(col, topic.scoreKey), topic.min, topic.max)}%`,
                backgroundColor: topic.getBadge(scoreOf(col, topic.scoreKey)!).color,
              }"
            />
          </div>

          <div class="flex justify-between text-[10px] text-[var(--color-text-muted)]">
            <span>{{ topic.lowLabel }}</span><span>{{ topic.highLabel }}</span>
          </div>
        </template>

        <p v-else class="text-sm text-[var(--color-text-muted)] italic">Geen data beschikbaar.</p>
        <div class="h-0.5 w-8 rounded-full mt-auto" :style="{ backgroundColor: col.color }" />
      </div>
    </div>
  </div>
</template>
