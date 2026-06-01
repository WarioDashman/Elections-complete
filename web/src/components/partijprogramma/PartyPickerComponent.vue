<script setup lang="ts">
defineProps<{
  partyOptions: {
    id:       number
    name:     string
    color:    string
    seats:    number | null
    selected: boolean
    disabled: boolean
  }[]
  maxParties:    number
  selectedCount: number
}>()

const emit = defineEmits<{ toggle: [id: number] }>()
</script>

<template>
  <div class="sticky top-20 z-10 bg-[var(--surface-card)] border-b border-[var(--color-border)] shadow-sm px-6 py-4">
    <div class="max-w-6xl mx-auto">
      <p class="text-xs font-semibold text-[var(--color-text-muted)] uppercase tracking-wider mb-3">
        Selecteer partijen ({{ selectedCount }}/{{ maxParties }})
      </p>
      <div class="flex flex-wrap gap-2">
        <button
          v-for="opt in partyOptions"
          :key="opt.id"
          @click="emit('toggle', opt.id)"
          class="flex items-center gap-1.5 px-3 py-1.5 rounded-full text-xs font-semibold border-2 transition-all"
          :class="opt.selected
            ? 'text-white border-transparent'
            : 'bg-[var(--surface-card)] text-[var(--color-text-muted)] border-[var(--color-border)] hover:border-[var(--color-border-hover)]'"
          :style="opt.selected ? { backgroundColor: opt.color, borderColor: opt.color } : {}"
          :disabled="opt.disabled"
        >
          <i class="fas fa-check text-[10px]" :class="opt.selected ? 'opacity-100' : 'opacity-0'" />
          {{ opt.name }}
          <span class="opacity-60">({{ opt.seats ?? '?' }})</span>
        </button>
      </div>
    </div>
  </div>
</template>
