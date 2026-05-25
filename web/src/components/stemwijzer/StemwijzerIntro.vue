<script setup lang="ts">
import type { Question } from '@/types'

const props = defineProps<{
    loading: boolean
    error: string
    questions: Question[]
}>()

defineEmits<{ start: [] }>()

const categories = computed(() => {
    const cats = [...new Set(props.questions.map(q => q.category).filter(Boolean))]
    return cats
})

import { computed } from 'vue'
</script>

<template>
    <div class="max-w-2xl mx-auto flex flex-col gap-6">

        <!-- Main intro card -->
        <div class="bg-[var(--surface-card)] border border-[var(--color-border)] rounded-2xl shadow-sm overflow-hidden">

            <!-- Top accent bar -->
            <div class="h-1 bg-gradient-to-r from-[var(--primary)] to-[var(--accent)]"></div>

            <div class="p-8">
                <div class="flex items-center gap-3 mb-6">
                    <div class="w-10 h-10 rounded-xl bg-[var(--primary)] flex items-center justify-center shrink-0">
                        <i class="fas fa-check-to-slot text-white text-sm"></i>
                    </div>
                    <div>
                        <h2 class="text-xl font-bold text-[var(--color-heading)] leading-tight">Wat is de Stemwijzer?</h2>
                        <p class="text-xs text-[var(--color-text-muted)] mt-0.5">Gebaseerd op TK2023 standpunten</p>
                    </div>
                </div>

                <p class="text-[var(--color-text-muted)] leading-relaxed mb-6">
                    De Stemwijzer helpt je ontdekken welke politieke partij het beste aansluit bij jouw mening.
                    Je krijgt een reeks politieke stellingen te zien en geeft aan of je het er
                    <strong class="text-[var(--color-heading)]">mee eens</strong>,
                    <strong class="text-[var(--color-heading)]">niet mee eens</strong> bent, of de stelling wilt
                    <strong class="text-[var(--color-heading)]">overslaan</strong>.
                    Daarna zie je welke partij het meest overeenkomt met jouw standpunten.
                </p>

                <!-- Stats row -->
                <div class="grid grid-cols-3 gap-3 mb-6">
                    <div class="bg-[var(--surface)] rounded-xl p-3 text-center">
                        <p class="text-2xl font-bold text-[var(--primary-text)]">{{ questions.length || 10 }}</p>
                        <p class="text-xs text-[var(--color-text-muted)] mt-0.5">Stellingen</p>
                    </div>
                    <div class="bg-[var(--surface)] rounded-xl p-3 text-center">
                        <p class="text-2xl font-bold text-[var(--primary-text)]">~3</p>
                        <p class="text-xs text-[var(--color-text-muted)] mt-0.5">Minuten</p>
                    </div>
                    <div class="bg-[var(--surface)] rounded-xl p-3 text-center">
                        <p class="text-2xl font-bold text-[var(--primary-text)]">10</p>
                        <p class="text-xs text-[var(--color-text-muted)] mt-0.5">Partijen</p>
                    </div>
                </div>

                <!-- Categories -->
                <div v-if="categories.length" class="mb-6">
                    <p class="text-xs font-semibold uppercase tracking-widest text-[var(--color-text-muted)] mb-2">Onderwerpen</p>
                    <div class="flex flex-wrap gap-2">
                        <span
                            v-for="cat in categories"
                            :key="cat"
                            class="px-2.5 py-1 text-xs font-medium rounded-full bg-[var(--primary-tint)] text-[var(--primary-text)] border border-[var(--color-border)]"
                        >
                            {{ cat }}
                        </span>
                    </div>
                </div>

                <button
                    class="w-full py-3 bg-[var(--primary)] text-white font-semibold rounded-xl hover:bg-[var(--primary-hover)] active:scale-[0.99] transition-all disabled:opacity-50 cursor-pointer text-sm"
                    :disabled="loading"
                    @click="$emit('start')"
                >
                    <i class="fas fa-play mr-2 text-xs"></i>
                    {{ loading ? 'Laden…' : 'Start de Stemwijzer' }}
                </button>

                <p v-if="error" class="mt-3 text-sm text-[var(--color-danger-text)] flex items-center gap-2">
                    <i class="fas fa-circle-exclamation"></i> {{ error }}
                </p>
            </div>
        </div>

        <!-- How it works -->
        <div class="bg-[var(--surface-card)] border border-[var(--color-border)] rounded-2xl p-6">
            <h3 class="text-sm font-bold text-[var(--color-heading)] mb-4 flex items-center gap-2">
                <i class="fas fa-circle-info text-[var(--accent)] text-xs"></i>
                Hoe werkt het?
            </h3>
            <div class="flex flex-col gap-3">
                <div v-for="(item, i) in [
                    { icon: 'fa-list-check', text: 'Lees elke stelling aandachtig en kies jouw standpunt.' },
                    { icon: 'fa-star', text: 'Markeer stellingen als &quot;Belangrijk&quot; om ze dubbel mee te laten wegen.' },
                    { icon: 'fa-forward', text: 'Niet zeker? Sla de stelling gewoon over — je kunt altijd terug.' },
                    { icon: 'fa-chart-bar', text: 'Na afloop zie je per partij hoe goed ze bij jou passen, inclusief een gedetailleerde vergelijking.' },
                ]" :key="i" class="flex items-start gap-3">
                    <div class="w-7 h-7 rounded-lg bg-[var(--surface)] flex items-center justify-center shrink-0 mt-0.5">
                        <i :class="['fas', item.icon, 'text-[var(--accent)] text-xs']"></i>
                    </div>
                    <p class="text-sm text-[var(--color-text-muted)] leading-relaxed" v-html="item.text"></p>
                </div>
            </div>
        </div>

    </div>
</template>
