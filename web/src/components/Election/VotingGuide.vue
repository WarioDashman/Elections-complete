<template>
  <div class="voting-guide">
    <!-- Introduction -->
    <div v-if="step === 'intro'">
      <h2>Stemwijzer</h2>
      <p>
        Beantwoord de stellingen en ontdek welke partij het beste bij jou past.
        Je kunt het eens of oneens zijn met een stelling, of hem overslaan.
      </p>
      <button @click="startGuide" :disabled="loading">
        {{ loading ? 'Laden...' : 'Start de stemwijzer' }}
      </button>
      <p v-if="error" class="error">{{ error }}</p>
    </div>

    <!-- Questions -->
    <div v-else-if="step === 'questions'">
      <div class="progress">
        Stelling {{ currentIndex + 1 }} van {{ questions.length }}
      </div>

      <div class="question-card">
        <p class="category">{{ currentQuestion?.category }}</p>
        <h3>{{ currentQuestion?.text }}</h3>

        <div class="answer-buttons">
          <button class="btn-agree" @click="answer('AGREE')">Eens</button>
          <button class="btn-skip" @click="answer('SKIP')">Overslaan</button>
          <button class="btn-disagree" @click="answer('DISAGREE')">Oneens</button>
        </div>
      </div>
    </div>

    <!-- Results -->
    <div v-else-if="step === 'results'">
      <h2>Jouw resultaten</h2>
      <p>Op basis van jouw antwoorden passen de partijen als volgt bij jou:</p>

      <div v-if="loadingResults" class="loading">Resultaten berekenen...</div>

      <ul v-else class="results-list">
        <li
          v-for="result in results"
          :key="result.partyName"
          class="result-item"
        >
          <span class="party-name">{{ result.partyName }}</span>
          <div class="match-bar-container">
            <div
              class="match-bar"
              :style="{ width: result.matchPercentage + '%' }"
            ></div>
          </div>
          <span class="match-percentage">{{ result.matchPercentage }}%</span>
        </li>
      </ul>

      <button @click="restart">Opnieuw starten</button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'

const API_BASE = 'http://localhost:8081'

interface Question {
  id: number
  text: string
  category: string
}

interface PartyMatchResult {
  partyName: string
  matchPercentage: number
}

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
    const response = await fetch(`${API_BASE}/voting-guide/questions`)
    if (!response.ok) throw new Error('Kon vragen niet ophalen')
    questions.value = await response.json()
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
    await submitAnswers()
  }
}

async function submitAnswers() {
  step.value = 'results'
  loadingResults.value = true
  try {
    const response = await fetch(`${API_BASE}/voting-guide/results`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(answers.value)
    })
    if (!response.ok) throw new Error('Kon resultaten niet berekenen')
    results.value = await response.json()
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

<style scoped>
.voting-guide {
  max-width: 640px;
  margin: 0 auto;
  padding: 2rem;
  font-family: sans-serif;
}

h2 {
  margin-bottom: 0.75rem;
}

.progress {
  font-size: 0.875rem;
  color: #666;
  margin-bottom: 1rem;
}

.question-card {
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 1.5rem;
  background: #fafafa;
}

.category {
  font-size: 0.8rem;
  text-transform: uppercase;
  color: #888;
  margin-bottom: 0.5rem;
}

.answer-buttons {
  display: flex;
  gap: 0.75rem;
  margin-top: 1.5rem;
  justify-content: center;
}

button {
  padding: 0.5rem 1.25rem;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 1rem;
}

.btn-agree {
  background: #4caf50;
  color: white;
}

.btn-agree:hover {
  background: #43a047;
}

.btn-disagree {
  background: #f44336;
  color: white;
}

.btn-disagree:hover {
  background: #e53935;
}

.btn-skip {
  background: #e0e0e0;
  color: #333;
}

.btn-skip:hover {
  background: #bdbdbd;
}

.results-list {
  list-style: none;
  padding: 0;
  margin: 1.5rem 0;
}

.result-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin-bottom: 0.75rem;
}

.party-name {
  width: 160px;
  font-weight: 600;
  font-size: 0.9rem;
  flex-shrink: 0;
}

.match-bar-container {
  flex: 1;
  background: #e0e0e0;
  border-radius: 4px;
  height: 12px;
  overflow: hidden;
}

.match-bar {
  height: 100%;
  background: #4caf50;
  border-radius: 4px;
  transition: width 0.4s ease;
}

.match-percentage {
  width: 40px;
  text-align: right;
  font-size: 0.875rem;
  color: #444;
}

.loading {
  color: #666;
  margin: 1rem 0;
}

.error {
  color: #f44336;
  margin-top: 0.5rem;
}
</style>
