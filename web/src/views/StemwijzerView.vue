<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { getQuestions, submitAnswers, getPartyPositions } from '@/services/votingGuideService'
import type { Question, PartyMatchResult, PartyPositionDto } from '@/types'
import StemwijzerIntro from '@/components/stemwijzer/StemwijzerIntro.vue'
import StemwijzerQuestion from '@/components/stemwijzer/StemwijzerQuestion.vue'
import StemwijzerResults from '@/components/stemwijzer/StemwijzerResults.vue'

const LS_KEY = 'stemwijzer_progress'

const step = ref<'intro' | 'questions' | 'results'>('intro')
const questions = ref<Question[]>([])
const currentIndex = ref(0)
const answers = ref<Record<number, string>>({})
const weights = ref<Record<number, number>>({})
const results = ref<PartyMatchResult[]>([])
const partyPositions = ref<PartyPositionDto[]>([])
const loading = ref(false)
const loadingResults = ref(false)
const error = ref('')

const currentQuestion = computed(() => questions.value[currentIndex.value])

/** Persist progress to localStorage so a refresh doesn't lose answers */
function saveProgress() {
    localStorage.setItem(LS_KEY, JSON.stringify({
        questions: questions.value,
        currentIndex: currentIndex.value,
        answers: answers.value,
        weights: weights.value,
    }))
}

function clearProgress() {
    localStorage.removeItem(LS_KEY)
}

onMounted(async () => {
    // Restore in-progress session if any
    try {
        const saved = localStorage.getItem(LS_KEY)
        if (saved) {
            const d = JSON.parse(saved)
            if (d.questions?.length) {
                questions.value = d.questions
                currentIndex.value = d.currentIndex ?? 0
                answers.value = d.answers ?? {}
                weights.value = d.weights ?? {}
                step.value = 'questions'
            }
        }
    } catch { /* ignore malformed data */ }

    // Always preload questions and party positions in the background
    try {
        const [qs, positions] = await Promise.all([getQuestions(), getPartyPositions()])
        questions.value = qs
        partyPositions.value = positions
    } catch { /* non-critical on intro */ }
})

async function startGuide() {
    loading.value = true
    error.value = ''
    try {
        const [qs, positions] = await Promise.all([getQuestions(), getPartyPositions()])
        questions.value = qs
        partyPositions.value = positions
        currentIndex.value = 0
        answers.value = {}
        weights.value = {}
        step.value = 'questions'
        saveProgress()
    } catch {
        error.value = 'Er ging iets mis. Controleer of de server actief is.'
    } finally {
        loading.value = false
    }
}

function handleAnswer(choice: string) {
    if (!currentQuestion.value) return
    answers.value[currentQuestion.value.id] = choice
    saveProgress()

    if (currentIndex.value < questions.value.length - 1) {
        currentIndex.value++
        saveProgress()
    } else {
        sendAnswers()
    }
}

function handleBack() {
    if (currentIndex.value > 0) {
        currentIndex.value--
        saveProgress()
    }
}

function toggleWeight(questionId: number) {
    weights.value[questionId] = (weights.value[questionId] ?? 1) === 2 ? 1 : 2
    saveProgress()
}

async function sendAnswers() {
    step.value = 'results'
    loadingResults.value = true
    clearProgress()
    try {
        results.value = await submitAnswers(answers.value, weights.value)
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
    weights.value = {}
    results.value = []
    currentIndex.value = 0
    clearProgress()
}
</script>

<template>
    <!-- Hero banner -->
    <div class="bg-[var(--primary)] text-white px-6 py-10">
        <div class="max-w-6xl mx-auto flex items-center justify-between gap-6 flex-wrap">

            <!-- Left: title -->
            <div>
                <div class="flex items-center gap-3 mb-2">
                    <i class="fas fa-check-to-slot text-[var(--accent)] text-lg"></i>
                    <h1 class="text-4xl font-bold leading-tight">Stemwijzer</h1>
                </div>
                <p class="text-white/60 text-base">
                    Ontdek welke partij het beste bij jouw standpunten past
                </p>

                <!-- Progress indicator when in questions step -->
                <div v-if="step === 'questions'" class="mt-4 flex items-center gap-3 text-sm text-white/70">
                    <i class="fas fa-list-check text-xs"></i>
                    <span>Stelling {{ currentIndex + 1 }} / {{ questions.length }}</span>
                    <span class="text-white/30">·</span>
                    <span>{{ Object.keys(answers).length }} beantwoord</span>
                    <span v-if="Object.values(weights).some(w => w === 2)" class="text-white/30">·</span>
                    <span v-if="Object.values(weights).some(w => w === 2)" class="flex items-center gap-1 text-[var(--accent)]">
                        <i class="fas fa-star text-[10px]"></i>
                        {{ Object.values(weights).filter(w => w === 2).length }} belangrijk
                    </span>
                </div>
            </div>

            <!-- Right: stats (intro only) -->
            <div v-if="step === 'intro'" class="flex items-center gap-6 shrink-0">
                <div class="text-center">
                    <p class="text-3xl font-black tabular-nums">{{ questions.length || 10 }}</p>
                    <div class="w-6 h-px bg-[var(--accent)] mx-auto my-1"></div>
                    <p class="text-white/60 text-xs uppercase tracking-wider">Stellingen</p>
                </div>
                <div class="w-px h-10 bg-white/20"></div>
                <div class="text-center">
                    <p class="text-3xl font-black tabular-nums">~3</p>
                    <div class="w-6 h-px bg-[var(--accent)] mx-auto my-1"></div>
                    <p class="text-white/60 text-xs uppercase tracking-wider">Minuten</p>
                </div>
                <div class="w-px h-10 bg-white/20"></div>
                <div class="text-center">
                    <p class="text-3xl font-black tabular-nums">10</p>
                    <div class="w-6 h-px bg-[var(--accent)] mx-auto my-1"></div>
                    <p class="text-white/60 text-xs uppercase tracking-wider">Partijen</p>
                </div>
            </div>

        </div>
    </div>

    <div class="max-w-3xl mx-auto px-6 py-10">
        <StemwijzerIntro
            v-if="step === 'intro'"
            :loading="loading"
            :error="error"
            :questions="questions"
            @start="startGuide"
        />

        <StemwijzerQuestion
            v-else-if="step === 'questions'"
            :question="currentQuestion"
            :current-index="currentIndex"
            :total="questions.length"
            :answers="answers"
            :weights="weights"
            @answer="handleAnswer"
            @back="handleBack"
            @toggle-weight="toggleWeight"
        />

        <StemwijzerResults
            v-else-if="step === 'results'"
            :results="results"
            :loading-results="loadingResults"
            :questions="questions"
            :answers="answers"
            :party-positions="partyPositions"
            @restart="restart"
        />
    </div>
</template>
