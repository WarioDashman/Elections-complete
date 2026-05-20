<script setup lang="ts">
import { computed, ref } from 'vue'
import { getQuestions, submitAnswers } from '@/services/votingGuideService'
import type { Question, PartyMatchResult } from '@/types'
import StemwijzerIntro from '@/components/stemwijzer/StemwijzerIntro.vue'
import StemwijzerQuestion from '@/components/stemwijzer/StemwijzerQuestion.vue'
import StemwijzerResults from '@/components/stemwijzer/StemwijzerResults.vue'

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

async function handleAnswer(choice: string) {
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
  <div class="bg-[var(--primary)] text-white px-6 py-10">
    <div class="max-w-6xl mx-auto">
      <h1 class="text-4xl font-bold leading-tight m-0">Stemwijzer</h1>
      <p class="text-white/60 mt-2 text-base m-0">
        Ontdek welke partij het beste bij jouw standpunten past
      </p>
    </div>
  </div>

  <div class="max-w-6xl mx-auto px-6 py-10">
    <StemwijzerIntro
      v-if="step === 'intro'"
      :loading="loading"
      :error="error"
      @start="startGuide"
    />

    <StemwijzerQuestion
      v-else-if="step === 'questions'"
      :question="currentQuestion"
      :current-index="currentIndex"
      :total="questions.length"
      @answer="handleAnswer"
    />

    <StemwijzerResults
      v-else-if="step === 'results'"
      :results="results"
      :loading-results="loadingResults"
      @restart="restart"
    />
  </div>
</template>
