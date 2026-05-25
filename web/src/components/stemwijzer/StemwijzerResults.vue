<script setup lang="ts">
import { ref, computed } from 'vue'
import type { PartyMatchResult, PartyPositionDto, Question } from '@/types'

const props = defineProps<{
    results: PartyMatchResult[]
    loadingResults: boolean
    questions: Question[]
    answers: Record<number, string>
    partyPositions: PartyPositionDto[]
}>()

const emit = defineEmits<{ restart: [] }>()

const expandedParty = ref<string | null>(null)
const showRestartConfirm = ref(false)

function toggleBreakdown(partyName: string) {
    expandedParty.value = expandedParty.value === partyName ? null : partyName
}

function confirmRestart() {
    showRestartConfirm.value = false
    emit('restart')
}

/** Get the party's stance on a specific question */
function partyStance(partyName: string, questionId: number): 'AGREE' | 'DISAGREE' | 'NEUTRAL' | null {
    return props.partyPositions.find(p => p.partyName === partyName && p.questionId === questionId)?.position ?? null
}

/** Compare user answer to party stance → 'match' | 'mismatch' | 'neutral' | 'skipped' */
function compareResult(partyName: string, questionId: number): 'match' | 'mismatch' | 'neutral' | 'skipped' {
    const userAnswer = props.answers[questionId]
    if (!userAnswer || userAnswer === 'SKIP') return 'skipped'
    const stance = partyStance(partyName, questionId)
    if (!stance) return 'skipped'
    if (stance === 'NEUTRAL') return 'neutral'
    return userAnswer === stance ? 'match' : 'mismatch'
}

const answeredCount = computed(() =>
    Object.values(props.answers).filter(a => a !== 'SKIP').length
)
</script>

<template>
    <div class="max-w-2xl mx-auto">

        <!-- Header -->
        <div class="mb-6">
            <h2 class="text-2xl font-bold text-[var(--color-heading)]">Jouw resultaten</h2>
            <p class="text-[var(--color-text-muted)] mt-1 text-sm">
                Op basis van {{ answeredCount }} beantwoorde {{ answeredCount === 1 ? 'stelling' : 'stellingen' }}.
                Klik op een partij voor een gedetailleerde vergelijking.
            </p>
        </div>

        <!-- Loading -->
        <div v-if="loadingResults" class="flex items-center gap-3 text-[var(--color-text-muted)] py-8">
            <i class="fas fa-spinner fa-spin"></i>
            <span>Resultaten berekenen…</span>
        </div>

        <!-- Results list -->
        <div v-else class="flex flex-col gap-2 mb-6">
            <div
                v-for="(result, i) in results"
                :key="result.partyName"
                class="rounded-2xl border overflow-hidden transition-all"
                :class="i === 0
                    ? 'border-[var(--accent)] shadow-md'
                    : 'border-[var(--color-border)]'"
            >
                <!-- Row header -->
                <button
                    class="w-full flex items-center gap-3 px-5 py-4 cursor-pointer transition-colors text-left"
                    :class="expandedParty === result.partyName
                        ? 'bg-[var(--surface)]'
                        : 'bg-[var(--surface-card)] hover:bg-[var(--surface)]'"
                    @click="toggleBreakdown(result.partyName)"
                >
                    <!-- Rank badge -->
                    <div
                        class="w-8 h-8 rounded-full flex items-center justify-center shrink-0 font-bold text-sm"
                        :class="i === 0
                            ? 'bg-[var(--accent)] text-[var(--primary)]'
                            : 'bg-[var(--surface)] text-[var(--color-text-muted)] border border-[var(--color-border)]'"
                    >
                        <i v-if="i === 0" class="fas fa-crown text-xs"></i>
                        <span v-else>{{ i + 1 }}</span>
                    </div>

                    <!-- Party name -->
                    <span
                        class="font-semibold text-sm shrink-0"
                        :class="i === 0 ? 'text-[var(--color-heading)] w-40' : 'text-[var(--color-heading)] w-40'"
                    >{{ result.partyName }}</span>

                    <!-- Progress bar -->
                    <div class="flex-1 bg-[var(--surface)] rounded-full h-2.5 overflow-hidden border border-[var(--color-border)]">
                        <div
                            class="h-full rounded-full transition-[width] duration-700"
                            :class="i === 0 ? 'bg-[var(--accent)]' : 'bg-[var(--primary-text)]'"
                            :style="{ width: result.matchPercentage + '%' }"
                        />
                    </div>

                    <!-- Percentage -->
                    <span
                        class="w-12 text-right text-sm font-bold shrink-0"
                        :class="i === 0 ? 'text-[var(--accent)]' : 'text-[var(--color-heading)]'"
                    >{{ result.matchPercentage }}%</span>

                    <!-- Chevron -->
                    <i
                        class="fas fa-chevron-down text-[var(--color-text-muted)] text-xs transition-transform shrink-0"
                        :class="expandedParty === result.partyName ? 'rotate-180' : ''"
                    ></i>
                </button>

                <!-- Top match badge -->
                <div v-if="i === 0 && expandedParty !== result.partyName" class="px-5 pb-3 bg-[var(--surface-card)]">
                    <span class="inline-flex items-center gap-1.5 text-xs font-semibold text-[var(--accent)] bg-[var(--accent)]/10 px-2.5 py-1 rounded-full">
                        <i class="fas fa-star text-[9px]"></i>
                        Beste match
                    </span>
                </div>

                <!-- Breakdown panel -->
                <div
                    v-if="expandedParty === result.partyName && questions.length"
                    class="border-t border-[var(--color-border)] bg-[var(--surface)]"
                >
                    <div class="px-5 py-3 border-b border-[var(--color-border)]">
                        <p class="text-xs font-bold uppercase tracking-widest text-[var(--color-text-muted)]">
                            Jouw antwoorden vs. {{ result.partyName }}
                        </p>
                    </div>
                    <div class="divide-y divide-[var(--color-border)]">
                        <div
                            v-for="q in questions"
                            :key="q.id"
                            class="px-5 py-3 flex items-start gap-3"
                        >
                            <!-- Match icon -->
                            <div class="mt-0.5 shrink-0">
                                <i
                                    v-if="compareResult(result.partyName, q.id) === 'match'"
                                    class="fas fa-check-circle text-green-500 text-sm"
                                    title="Overeenkomst"
                                ></i>
                                <i
                                    v-else-if="compareResult(result.partyName, q.id) === 'mismatch'"
                                    class="fas fa-times-circle text-red-500 text-sm"
                                    title="Verschil"
                                ></i>
                                <i
                                    v-else-if="compareResult(result.partyName, q.id) === 'neutral'"
                                    class="fas fa-minus-circle text-[var(--color-text-muted)] text-sm"
                                    title="Neutraal"
                                ></i>
                                <i
                                    v-else
                                    class="fas fa-circle-dashed text-[var(--color-border)] text-sm"
                                    title="Overgeslagen"
                                ></i>
                            </div>
                            <div class="flex-1 min-w-0">
                                <p class="text-xs text-[var(--color-heading)] leading-snug">{{ q.text }}</p>
                                <div class="flex items-center gap-3 mt-1.5 flex-wrap">
                                    <!-- User answer -->
                                    <span class="text-[10px] text-[var(--color-text-muted)]">
                                        Jij:
                                        <span class="font-semibold"
                                            :class="{
                                                'text-[var(--primary-text)]': answers[q.id] === 'AGREE',
                                                'text-red-500': answers[q.id] === 'DISAGREE',
                                                'text-[var(--color-text-muted)]': !answers[q.id] || answers[q.id] === 'SKIP'
                                            }"
                                        >
                                            {{ answers[q.id] === 'AGREE' ? 'Eens' : answers[q.id] === 'DISAGREE' ? 'Oneens' : 'Overgeslagen' }}
                                        </span>
                                    </span>
                                    <!-- Party stance -->
                                    <span class="text-[10px] text-[var(--color-text-muted)]">
                                        {{ result.partyName }}:
                                        <span class="font-semibold"
                                            :class="{
                                                'text-[var(--primary-text)]': partyStance(result.partyName, q.id) === 'AGREE',
                                                'text-red-500': partyStance(result.partyName, q.id) === 'DISAGREE',
                                                'text-[var(--color-text-muted)]': partyStance(result.partyName, q.id) === 'NEUTRAL'
                                            }"
                                        >
                                            {{ partyStance(result.partyName, q.id) === 'AGREE' ? 'Eens' : partyStance(result.partyName, q.id) === 'DISAGREE' ? 'Oneens' : 'Neutraal' }}
                                        </span>
                                    </span>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- Restart button / confirm -->
        <div v-if="!showRestartConfirm">
            <button
                class="px-5 py-2.5 bg-[var(--surface-card)] text-[var(--color-text-muted)] text-sm font-medium rounded-xl border border-[var(--color-border)] hover:bg-[var(--surface)] hover:text-[var(--color-heading)] transition-colors cursor-pointer"
                @click="showRestartConfirm = true"
            >
                <i class="fas fa-rotate-left mr-1.5 text-xs"></i>
                Opnieuw starten
            </button>
        </div>

        <!-- Restart confirmation -->
        <div v-else class="bg-[var(--surface-card)] border border-[var(--color-border)] rounded-xl p-5 flex items-center gap-4 flex-wrap">
            <p class="text-sm text-[var(--color-heading)] flex-1">
                Weet je zeker dat je opnieuw wilt beginnen? Al je antwoorden worden gewist.
            </p>
            <div class="flex gap-2">
                <button
                    class="px-4 py-2 text-sm font-medium rounded-lg bg-[var(--surface)] border border-[var(--color-border)] text-[var(--color-text-muted)] hover:text-[var(--color-heading)] transition-colors cursor-pointer"
                    @click="showRestartConfirm = false"
                >
                    Annuleren
                </button>
                <button
                    class="px-4 py-2 text-sm font-semibold rounded-lg bg-red-600 text-white hover:bg-red-700 transition-colors cursor-pointer"
                    @click="confirmRestart"
                >
                    Ja, opnieuw
                </button>
            </div>
        </div>

    </div>
</template>
