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
  <div class="max-w-2xl mx-auto px-8 py-8">

    <!-- Introduction -->
    <div v-if="step === 'intro'">
      <h2 class="text-2xl font-semibold mb-3">Stemwijzer</h2>
      <p class="text-[#5b6472] mb-6">
        Beantwoord de stellingen en ontdek welke partij het beste bij jou past.
        Je kunt het eens of oneens zijn met een stelling, of hem overslaan.
      </p>
      <button
        class="px-5 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 disabled:opacity-50 cursor-pointer"
        :disabled="loading"
        @click="startGuide"
      >
        {{ loading ? 'Laden...' : 'Start de stemwijzer' }}
      </button>
      <p v-if="error" class="mt-3 text-red-600 text-sm">{{ error }}</p>
    </div>

    <!-- Questions -->
    <div v-else-if="step === 'questions'">
      <p class="text-sm text-[#6b7280] mb-4">
        Stelling {{ currentIndex + 1 }} van {{ questions.length }}
      </p>

      <div class="border border-[#dde1e7] rounded-lg p-6 bg-[#fafafa]">
        <p class="text-xs uppercase tracking-wide text-[#888] mb-2">
          {{ currentQuestion?.category }}
        </p>
        <h3 class="text-lg font-medium mb-6">{{ currentQuestion?.text }}</h3>

        <div class="flex gap-3 justify-center">
          <button
            class="px-5 py-2 bg-green-600 text-white rounded-md hover:bg-green-700 cursor-pointer"
            @click="answer('AGREE')"
          >
            Eens
          </button>
          <button
            class="px-5 py-2 bg-[#e0e0e0] text-[#333] rounded-md hover:bg-[#bdbdbd] cursor-pointer"
            @click="answer('SKIP')"
          >
            Overslaan
          </button>
          <button
            class="px-5 py-2 bg-red-500 text-white rounded-md hover:bg-red-600 cursor-pointer"
            @click="answer('DISAGREE')"
          >
            Oneens
          </button>
        </div>
      </div>
    </div>

    <!-- Results -->
    <div v-else-if="step === 'results'">
      <h2 class="text-2xl font-semibold mb-2">Jouw resultaten</h2>
      <p class="text-[#5b6472] mb-6">
        Op basis van jouw antwoorden passen de partijen als volgt bij jou:
      </p>

      <p v-if="loadingResults" class="text-[#6b7280]">Resultaten berekenen...</p>

      <ul v-else class="space-y-3 mb-8">
        <li
          v-for="result in results"
          :key="result.partyName"
          class="flex items-center gap-3"
        >
          <span class="w-40 font-semibold text-sm shrink-0">{{ result.partyName }}</span>
          <div class="flex-1 bg-[#e0e0e0] rounded h-3 overflow-hidden">
            <div
              class="h-full bg-green-500 rounded transition-[width] duration-400"
              :style="{ width: result.matchPercentage + '%' }"
            />
          </div>
          <span class="w-10 text-right text-sm text-[#444]">{{ result.matchPercentage }}%</span>
        </li>
      </ul>

      <button
        class="px-5 py-2 bg-[#e0e0e0] text-[#333] rounded-md hover:bg-[#bdbdbd] cursor-pointer"
        @click="restart"
      >
        Opnieuw starten
      </button>
    </div>

  </div>
</template>
