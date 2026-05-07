<script setup lang="ts">
import { computed, ref } from 'vue'
import {
  getQuestions,
  submitAnswers,
  type Question,
  type PartyMatchResult,
} from '@/services/votingGuideService'

const step = ref<'intro' | 'questions' | 'results'>('intro')
const questions = ref<Question[]>([])
const currentIndex = ref(0)
const answers = ref<Record<number, string>>({})
const results = ref<PartyMatchResult[]>([])
const loading = ref(false)
const loadingResults = ref(false)
const error = ref('')

const currentQuestion = computed(() => questions.value[currentIndex.value])

async function startGuide() {
  loading.value = true
  error.value = ''
  try {
    questions.value = await getQuestions()
    currentIndex.value = 0
    answers.value = {}
    step.value = 'questions'
  } catch {
    error.value = 'Er ging iets mis. Controleer of de server actief is.'
  } finally {
    loading.value = false
  }
}

async function answer(choice: string) {
  if (!currentQuestion.value) return
  answers.value[currentQuestion.value.id] = choice

  if (currentIndex.value < questions.value.length - 1) {
    currentIndex.value++
  } else {
    await sendAnswers()
  }
}

async function sendAnswers() {
  step.value = 'results'
  loadingResults.value = true
  try {
    results.value = await submitAnswers(answers.value)
  } catch {
    error.value = 'Kon resultaten niet laden.'
  } finally {
    loadingResults.value = false
  }
}

function restart() {
  step.value = 'intro'
  questions.value = []
  answers.value = {}
  results.value = []
  currentIndex.value = 0
}
</script>

<template>
  <!-- Hero banner -->
  <div class="bg-[#15365F] text-white px-6 py-10">
    <div class="max-w-6xl mx-auto">
      <h1 class="text-4xl font-bold leading-tight m-0">Stemwijzer</h1>
      <p class="text-white/60 mt-2 text-base m-0">
        Ontdek welke partij het beste bij jouw standpunten past
      </p>
    </div>
  </div>

  <div class="max-w-6xl mx-auto px-6 py-10">

    <!-- Introduction -->
    <div v-if="step === 'intro'" class="max-w-2xl mx-auto">
      <div class="bg-white border border-[#e5e7eb] rounded-xl p-8 shadow-sm">
        <h2 class="text-xl font-semibold text-[#111827] m-0 mb-3">Hoe werkt het?</h2>
        <p class="text-[#6b7280] leading-relaxed m-0 mb-6">
          Beantwoord de stellingen en ontdek welke partij het beste bij jou past.
          Je kunt het eens of oneens zijn met een stelling, of hem overslaan.
        </p>
        <button
          class="px-6 py-2.5 bg-[#15365F] text-white text-sm font-medium rounded-lg
                 hover:bg-[#1d4a80] transition-colors disabled:opacity-50 cursor-pointer"
          :disabled="loading"
          @click="startGuide"
        >
          {{ loading ? 'Laden…' : 'Start de stemwijzer' }}
        </button>
        <p v-if="error" class="mt-4 text-red-600 text-sm m-0">{{ error }}</p>
      </div>
    </div>

    <!-- Questions -->
    <div v-else-if="step === 'questions'" class="max-w-2xl mx-auto">
      <!-- Progress -->
      <div class="mb-6">
        <div class="flex justify-between text-sm text-[#6b7280] mb-2">
          <span>Stelling {{ currentIndex + 1 }} van {{ questions.length }}</span>
          <span>{{ Math.round(((currentIndex + 1) / questions.length) * 100) }}%</span>
        </div>
        <div class="w-full bg-[#e5e7eb] rounded-full h-1.5">
          <div
            class="h-1.5 bg-[#C3A456] rounded-full transition-[width] duration-300"
            :style="{ width: ((currentIndex + 1) / questions.length * 100) + '%' }"
          />
        </div>
      </div>

      <div class="bg-white border border-[#e5e7eb] rounded-xl p-8 shadow-sm">
        <p v-if="currentQuestion?.category" class="text-xs font-semibold uppercase tracking-widest text-[#C3A456] m-0 mb-2">
          {{ currentQuestion.category }}
        </p>
        <h3 class="text-xl font-semibold text-[#111827] leading-snug m-0 mb-8">
          {{ currentQuestion?.text }}
        </h3>

        <div class="flex gap-3 justify-center flex-wrap">
          <button
            class="px-6 py-2.5 bg-[#15365F] text-white text-sm font-medium rounded-lg
                   hover:bg-[#1d4a80] transition-colors cursor-pointer"
            @click="answer('AGREE')"
          >
            Eens
          </button>
          <button
            class="px-6 py-2.5 bg-white text-[#6b7280] text-sm font-medium rounded-lg border border-[#e5e7eb]
                   hover:bg-[#f9fafb] hover:text-[#111827] transition-colors cursor-pointer"
            @click="answer('SKIP')"
          >
            Overslaan
          </button>
          <button
            class="px-6 py-2.5 bg-red-700 text-white text-sm font-medium rounded-lg
                   hover:bg-red-800 transition-colors cursor-pointer"
            @click="answer('DISAGREE')"
          >
            Oneens
          </button>
        </div>
      </div>
    </div>

    <!-- Results -->
    <div v-else-if="step === 'results'">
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
        @click="restart"
      >
        Opnieuw starten
      </button>
    </div>

  </div>
</template>
