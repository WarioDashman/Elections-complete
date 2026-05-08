<script setup lang="ts">
import type { Question } from '@/services/votingGuideService'

defineProps<{
  question: Question | undefined
  currentIndex: number
  total: number
}>()

defineEmits<{
  answer: [choice: string]
}>()
</script>

<template>
  <div class="max-w-2xl mx-auto">
    <!-- Progress -->
    <div class="mb-6">
      <div class="flex justify-between text-sm text-[#6b7280] mb-2">
        <span>Stelling {{ currentIndex + 1 }} van {{ total }}</span>
        <span>{{ Math.round(((currentIndex + 1) / total) * 100) }}%</span>
      </div>
      <div class="w-full bg-[#e5e7eb] rounded-full h-1.5">
        <div
          class="h-1.5 bg-[#C3A456] rounded-full transition-[width] duration-300"
          :style="{ width: ((currentIndex + 1) / total * 100) + '%' }"
        />
      </div>
    </div>

    <div class="bg-white border border-[#e5e7eb] rounded-xl p-8 shadow-sm">
      <p v-if="question?.category" class="text-xs font-semibold uppercase tracking-widest text-[#C3A456] m-0 mb-2">
        {{ question.category }}
      </p>
      <h3 class="text-xl font-semibold text-[#111827] leading-snug m-0 mb-8">
        {{ question?.text }}
      </h3>

      <div class="flex gap-3 justify-center flex-wrap">
        <button
          class="px-6 py-2.5 bg-[#15365F] text-white text-sm font-medium rounded-lg
                 hover:bg-[#1d4a80] transition-colors cursor-pointer"
          @click="$emit('answer', 'AGREE')"
        >
          Eens
        </button>
        <button
          class="px-6 py-2.5 bg-white text-[#6b7280] text-sm font-medium rounded-lg border border-[#e5e7eb]
                 hover:bg-[#f9fafb] hover:text-[#111827] transition-colors cursor-pointer"
          @click="$emit('answer', 'SKIP')"
        >
          Overslaan
        </button>
        <button
          class="px-6 py-2.5 bg-red-700 text-white text-sm font-medium rounded-lg
                 hover:bg-red-800 transition-colors cursor-pointer"
          @click="$emit('answer', 'DISAGREE')"
        >
          Oneens
        </button>
      </div>
    </div>
  </div>
</template>
