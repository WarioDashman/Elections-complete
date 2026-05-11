<script setup lang="ts">
import { ref } from 'vue'
import type { Party } from '@/types'

const props = defineProps<{ party: Party; partyColor?: string }>()

const isExpanded = ref(false)

function toggle() {
  isExpanded.value = !isExpanded.value
}
</script>

<template>
  <div class="bg-white rounded-2xl border border-gray-100 shadow-sm overflow-hidden">

    <!-- Expand/collapse header -->
    <button
      @click="toggle"
      class="w-full px-6 py-4 flex items-center justify-between gap-3 hover:bg-gray-50 transition-colors text-left cursor-pointer"
    >
      <div class="flex items-center gap-3">
        <div
          class="w-8 h-8 rounded-xl flex items-center justify-center text-white text-sm shrink-0"
          :style="{ backgroundColor: partyColor ?? '#15365F' }"
        >
          <i class="fas fa-clock-rotate-left" />
        </div>
        <div>
          <h3 class="text-sm font-bold text-gray-800">Partijgeschiedenis</h3>
          <p class="text-xs text-gray-400">Historische achtergrond · Wikipedia</p>
        </div>
      </div>
      <i
        class="fas fa-chevron-down text-gray-400 text-sm transition-transform duration-200 shrink-0"
        :class="{ 'rotate-180': isExpanded }"
      />
    </button>

    <!-- Collapsible body -->
    <Transition
      enter-active-class="transition-all duration-300 ease-out"
      enter-from-class="opacity-0 max-h-0"
      enter-to-class="opacity-100 max-h-[2000px]"
      leave-active-class="transition-all duration-200 ease-in"
      leave-from-class="opacity-100 max-h-[2000px]"
      leave-to-class="opacity-0 max-h-0"
    >
      <div v-if="isExpanded" class="overflow-hidden">
        <div class="px-6 pb-6 flex flex-col gap-4">

          <!-- History text -->
          <div
            v-if="party.historyText"
            class="text-sm text-gray-600 leading-relaxed bg-gray-50 rounded-xl px-4 py-3 border border-gray-100"
          >
            {{ party.historyText }}
          </div>
          <div v-else class="text-sm text-gray-400 italic">
            Geen historische tekst beschikbaar voor deze partij.
          </div>

          <!-- Wikipedia source link -->
          <div v-if="party.wikipediaUrl" class="pt-1">
            <a
              :href="party.wikipediaUrl"
              target="_blank"
              rel="noopener noreferrer"
              class="inline-flex items-center gap-1.5 text-xs text-[#15365F] hover:underline no-underline"
            >
              <i class="fas fa-arrow-up-right-from-square text-[10px]" />
              Lees meer op Wikipedia
            </a>
          </div>

        </div>
      </div>
    </Transition>
  </div>
</template>
