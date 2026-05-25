<script setup lang="ts">
import { computed, onMounted, onUnmounted } from 'vue'
import type { Question } from '@/types'

const props = defineProps<{
    question: Question | undefined
    currentIndex: number
    total: number
    answers: Record<number, string>
    weights: Record<number, number>
}>()

const emit = defineEmits<{
    answer: [choice: string]
    back: []
    toggleWeight: [questionId: number]
}>()

const isImportant = computed(() =>
    props.question ? (props.weights[props.question.id] ?? 1) === 2 : false
)

const previousAnswer = computed(() =>
    props.question ? props.answers[props.question.id] : undefined
)

function handleKey(e: KeyboardEvent) {
    if (['INPUT', 'TEXTAREA'].includes((e.target as HTMLElement)?.tagName)) return
    if (e.key === '1') emit('answer', 'AGREE')
    else if (e.key === '2') emit('answer', 'SKIP')
    else if (e.key === '3') emit('answer', 'DISAGREE')
    else if ((e.key === 'ArrowLeft' || e.key === 'Backspace') && props.currentIndex > 0) emit('back')
    else if (e.key === 'i' || e.key === 'I') props.question && emit('toggleWeight', props.question.id)
}

onMounted(() => window.addEventListener('keydown', handleKey))
onUnmounted(() => window.removeEventListener('keydown', handleKey))
</script>

<template>
    <div class="max-w-2xl mx-auto">

        <!-- Progress -->
        <div class="mb-5">
            <div class="flex justify-between text-xs text-[var(--color-text-muted)] mb-2">
                <span>Stelling {{ currentIndex + 1 }} van {{ total }}</span>
                <span>{{ Math.round(((currentIndex + 1) / total) * 100) }}% voltooid</span>
            </div>
            <div class="w-full bg-[var(--surface)] rounded-full h-1.5 border border-[var(--color-border)]">
                <div
                    class="h-full bg-[var(--accent)] rounded-full transition-[width] duration-300"
                    :style="{ width: ((currentIndex + 1) / total * 100) + '%' }"
                />
            </div>
            <!-- Mini answered dots -->
            <div class="flex gap-1 mt-2 flex-wrap">
                <div
                    v-for="i in total"
                    :key="i"
                    class="h-1 rounded-full transition-all duration-200"
                    :class="[
                        i - 1 < currentIndex
                            ? answers[Object.keys(answers)[i - 1] as unknown as number]
                                ? 'bg-[var(--accent)]'
                                : 'bg-[var(--color-border)]'
                            : i - 1 === currentIndex
                                ? 'bg-[var(--primary-text)]'
                                : 'bg-[var(--color-border)]',
                        'flex-1 min-w-0'
                    ]"
                />
            </div>
        </div>

        <div
            class="bg-[var(--surface-card)] border rounded-2xl shadow-sm overflow-hidden transition-all"
            :class="isImportant ? 'border-[var(--accent)]' : 'border-[var(--color-border)]'"
        >
            <!-- Important banner -->
            <div
                v-if="isImportant"
                class="bg-[var(--accent)] px-5 py-2 flex items-center gap-2"
            >
                <i class="fas fa-star text-[var(--primary)] text-xs"></i>
                <span class="text-xs font-bold text-[var(--primary)] uppercase tracking-wider">Dubbel gewicht</span>
            </div>

            <div class="p-7">
                <!-- Category + weight toggle -->
                <div class="flex items-center justify-between mb-3">
                    <span v-if="question?.category" class="text-xs font-bold uppercase tracking-widest text-[var(--accent)]">
                        {{ question.category }}
                    </span>
                    <button
                        v-if="question"
                        class="flex items-center gap-1.5 text-xs font-medium px-3 py-1.5 rounded-lg border transition-all cursor-pointer"
                        :class="isImportant
                            ? 'bg-[var(--accent)] text-[var(--primary)] border-[var(--accent)]'
                            : 'bg-[var(--surface)] text-[var(--color-text-muted)] border-[var(--color-border)] hover:border-[var(--accent)] hover:text-[var(--accent)]'"
                        :title="isImportant ? 'Verwijder dubbel gewicht (I)' : 'Markeer als belangrijk — telt dubbel (I)'"
                        @click="$emit('toggleWeight', question!.id)"
                    >
                        <i class="fas fa-star text-[9px]"></i>
                        {{ isImportant ? 'Belangrijk' : 'Markeer als belangrijk' }}
                    </button>
                </div>

                <h3 class="text-xl font-semibold text-[var(--color-heading)] leading-snug mb-8">
                    {{ question?.text }}
                </h3>

                <!-- Previous answer indicator -->
                <div v-if="previousAnswer" class="mb-4 flex items-center gap-2 text-xs text-[var(--color-text-muted)]">
                    <i class="fas fa-rotate-left text-[10px]"></i>
                    Vorig antwoord:
                    <span
                        class="font-semibold"
                        :class="{
                            'text-[var(--primary-text)]': previousAnswer === 'AGREE',
                            'text-red-500': previousAnswer === 'DISAGREE',
                            'text-[var(--color-text-muted)]': previousAnswer === 'SKIP',
                        }"
                    >
                        {{ previousAnswer === 'AGREE' ? 'Eens' : previousAnswer === 'DISAGREE' ? 'Oneens' : 'Overgeslagen' }}
                    </span>
                </div>

                <!-- Answer buttons -->
                <div class="flex gap-3 flex-wrap">
                    <button
                        class="flex-1 min-w-[80px] flex flex-col items-center gap-1.5 py-3 px-4 rounded-xl border-2 font-semibold text-sm transition-all cursor-pointer"
                        :class="previousAnswer === 'AGREE'
                            ? 'bg-[var(--primary)] text-white border-[var(--primary)]'
                            : 'bg-[var(--surface)] text-[var(--primary-text)] border-[var(--color-border)] hover:border-[var(--primary)] hover:bg-[var(--primary-tint)]'"
                        @click="$emit('answer', 'AGREE')"
                    >
                        <i class="fas fa-thumbs-up text-xs"></i>
                        <span>Eens</span>
                        <span class="text-[10px] opacity-50 font-normal">1</span>
                    </button>

                    <button
                        class="flex-1 min-w-[80px] flex flex-col items-center gap-1.5 py-3 px-4 rounded-xl border-2 font-semibold text-sm transition-all cursor-pointer"
                        :class="previousAnswer === 'SKIP'
                            ? 'bg-[var(--color-text-muted)] text-white border-[var(--color-text-muted)]'
                            : 'bg-[var(--surface)] text-[var(--color-text-muted)] border-[var(--color-border)] hover:border-[var(--color-text-muted)] hover:bg-[var(--surface)]'"
                        @click="$emit('answer', 'SKIP')"
                    >
                        <i class="fas fa-minus text-xs"></i>
                        <span>Overslaan</span>
                        <span class="text-[10px] opacity-50 font-normal">2</span>
                    </button>

                    <button
                        class="flex-1 min-w-[80px] flex flex-col items-center gap-1.5 py-3 px-4 rounded-xl border-2 font-semibold text-sm transition-all cursor-pointer"
                        :class="previousAnswer === 'DISAGREE'
                            ? 'bg-red-600 text-white border-red-600'
                            : 'bg-[var(--surface)] text-red-500 border-[var(--color-border)] hover:border-red-500 hover:bg-red-50 dark:hover:bg-red-950/20'"
                        @click="$emit('answer', 'DISAGREE')"
                    >
                        <i class="fas fa-thumbs-down text-xs"></i>
                        <span>Oneens</span>
                        <span class="text-[10px] opacity-50 font-normal">3</span>
                    </button>
                </div>
            </div>

            <!-- Footer: back + keyboard hint -->
            <div class="px-7 pb-5 flex items-center justify-between">
                <button
                    v-if="currentIndex > 0"
                    class="flex items-center gap-1.5 text-sm text-[var(--color-text-muted)] hover:text-[var(--color-heading)] transition-colors cursor-pointer"
                    @click="$emit('back')"
                >
                    <i class="fas fa-arrow-left text-xs"></i>
                    Vorige stelling
                    <span class="text-[10px] opacity-50 ml-1">←</span>
                </button>
                <div v-else></div>

                <p class="text-[10px] text-[var(--color-text-muted)] opacity-60">
                    Toetsen: 1 · 2 · 3 · ← terug · I = belangrijk
                </p>
            </div>
        </div>

    </div>
</template>
