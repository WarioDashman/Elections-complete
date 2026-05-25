<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps<{
  page: number        // 0-based current page
  total: number       // total number of items
  pageSize: number    // items per page
}>()

const emit = defineEmits<{
  'update:page': [page: number]
}>()

const totalPages = computed(() => Math.ceil(props.total / props.pageSize))

const from = computed(() => props.page * props.pageSize + 1)
const to   = computed(() => Math.min((props.page + 1) * props.pageSize, props.total))

// Show at most 7 page buttons; collapse into ellipsis for large sets
const visiblePages = computed(() => {
  const total = totalPages.value
  const cur   = props.page + 1   // 1-based
  if (total <= 7) return Array.from({ length: total }, (_, i) => i + 1)

  const pages: (number | '…')[] = []
  if (cur <= 4) {
    pages.push(1, 2, 3, 4, 5, '…', total)
  } else if (cur >= total - 3) {
    pages.push(1, '…', total - 4, total - 3, total - 2, total - 1, total)
  } else {
    pages.push(1, '…', cur - 1, cur, cur + 1, '…', total)
  }
  return pages
})
</script>

<template>
  <div v-if="totalPages > 1" class="flex items-center justify-between mt-4 px-1">

    <!-- Item range label -->
    <span class="text-sm text-[var(--color-text-muted)] tabular-nums">
      {{ from }}–{{ to }} van {{ total }}
    </span>

    <div class="flex items-center gap-2">
      <!-- Previous -->
      <button
        :disabled="page === 0"
        class="flex items-center gap-1.5 px-3 py-1.5 rounded-lg border border-[var(--color-border)] text-sm text-[var(--color-text-muted)]
               hover:border-[var(--primary-text)] hover:text-[var(--primary-text)] disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
        @click="emit('update:page', page - 1)"
      >
        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
        </svg>
        Vorige
      </button>

      <!-- Page numbers -->
      <div class="flex items-center gap-1">
        <template v-for="p in visiblePages" :key="p">
          <span v-if="p === '…'" class="w-8 h-8 flex items-center justify-center text-[var(--color-text-muted)] text-sm select-none">
            …
          </span>
          <button
            v-else
            class="w-8 h-8 rounded-lg text-sm font-medium transition-colors"
            :class="page === (p as number) - 1
              ? 'bg-[var(--primary)] text-white'
              : 'text-[var(--color-text-muted)] hover:bg-[var(--color-background-soft)]'"
            @click="emit('update:page', (p as number) - 1)"
          >
            {{ p }}
          </button>
        </template>
      </div>

      <!-- Next -->
      <button
        :disabled="page >= totalPages - 1"
        class="flex items-center gap-1.5 px-3 py-1.5 rounded-lg border border-[var(--color-border)] text-sm text-[var(--color-text-muted)]
               hover:border-[var(--primary-text)] hover:text-[var(--primary-text)] disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
        @click="emit('update:page', page + 1)"
      >
        Volgende
        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
        </svg>
      </button>
    </div>
  </div>
</template>
