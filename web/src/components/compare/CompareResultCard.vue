<script setup lang="ts">
import { formatNumber } from '@/utils/formatters'
import type { Party, Candidate } from '@/types'

defineProps<{
    compareType: 'parties' | 'candidates'
    party: Party | null
    candidate: Candidate | null
    votes: number
    label: string
    scopeLabel: string
    isWinner: boolean
    side: 'A' | 'B'
}>()
</script>

<template>
    <div class="bg-[var(--surface-card)] rounded-xl p-6 shadow-sm relative"
         :class="side === 'A' ? 'border-2 border-[var(--primary)]' : 'border-2 border-[var(--accent)]'">

        <span v-if="isWinner"
              class="absolute top-4 right-4 text-xs font-semibold px-2.5 py-1 rounded-full text-white"
              :class="side === 'A' ? 'bg-[var(--primary)]' : 'bg-[var(--accent)]'">
            🏆 Winnaar
        </span>

        <p class="text-xs font-semibold uppercase tracking-widest mb-3"
           :class="side === 'A' ? 'text-[var(--primary-text)]' : 'text-[var(--accent)]'">
            {{ label }}
        </p>

        <template v-if="compareType === 'parties' && party">
            <p v-if="party.description" class="text-sm text-[var(--color-text)] leading-relaxed mb-4 line-clamp-3">
                {{ party.description }}
            </p>
            <div class="flex flex-col gap-2 text-sm">
                <div v-if="party.leader" class="flex justify-between">
                    <span class="text-[var(--color-text-muted)]">Lijsttrekker</span>
                    <span class="font-medium text-[var(--color-heading)]">{{ party.leader }}</span>
                </div>
                <div v-if="party.foundingYear" class="flex justify-between">
                    <span class="text-[var(--color-text-muted)]">Opgericht</span>
                    <span class="font-medium text-[var(--color-heading)]">{{ party.foundingYear }}</span>
                </div>
                <div v-if="party.headquarters" class="flex justify-between">
                    <span class="text-[var(--color-text-muted)]">Hoofdkantoor</span>
                    <span class="font-medium text-[var(--color-heading)]">{{ party.headquarters }}</span>
                </div>
                <div class="flex justify-between pt-2 border-t border-[var(--color-border)] mt-1">
                    <span class="text-[var(--color-text-muted)]">Stemmen ({{ scopeLabel }})</span>
                    <span class="font-bold text-base"
                          :class="side === 'A' ? 'text-[var(--primary-text)]' : 'text-[var(--accent)]'">
                        {{ formatNumber(votes) }}
                    </span>
                </div>
            </div>
            <div v-if="party.ideologies?.length" class="flex flex-wrap gap-1.5 mt-4">
                <span v-for="tag in party.ideologies" :key="tag"
                      class="px-2 py-0.5 text-xs rounded-full"
                      :class="side === 'A' ? 'bg-[var(--primary-tint)] text-[var(--primary-text)]' : 'bg-[var(--accent)]/15 text-[var(--accent)]'">
                    {{ tag }}
                </span>
            </div>
        </template>

        <template v-else-if="compareType === 'candidates' && candidate">
            <div class="flex flex-col gap-2 text-sm">
                <div v-if="candidate.partyName" class="flex justify-between">
                    <span class="text-[var(--color-text-muted)]">Partij</span>
                    <span class="font-medium text-[var(--color-heading)]">{{ candidate.partyName }}</span>
                </div>
                <div v-if="candidate.listPosition" class="flex justify-between">
                    <span class="text-[var(--color-text-muted)]">Lijstpositie</span>
                    <span class="font-medium text-[var(--color-heading)]">#{{ candidate.listPosition }}</span>
                </div>
                <div v-if="candidate.gender" class="flex justify-between">
                    <span class="text-[var(--color-text-muted)]">Geslacht</span>
                    <span class="font-medium text-[var(--color-heading)]">
                        {{ candidate.gender === 'male' ? 'Man' : candidate.gender === 'female' ? 'Vrouw' : candidate.gender }}
                    </span>
                </div>
                <div v-if="candidate.locality" class="flex justify-between">
                    <span class="text-[var(--color-text-muted)]">Woonplaats</span>
                    <span class="font-medium text-[var(--color-heading)]">{{ candidate.locality }}</span>
                </div>
                <div class="flex justify-between pt-2 border-t border-[var(--color-border)] mt-1">
                    <span class="text-[var(--color-text-muted)]">Stemmen ({{ scopeLabel }})</span>
                    <span class="font-bold text-base"
                          :class="side === 'A' ? 'text-[var(--primary-text)]' : 'text-[var(--accent)]'">
                        {{ formatNumber(votes) }}
                    </span>
                </div>
            </div>
            <span v-if="candidate.elected"
                  class="inline-flex items-center gap-1 text-xs px-2.5 py-1 rounded-full bg-[var(--badge-elected-bg)] text-[var(--badge-elected-text)] font-medium mt-4">
                ✓ Gekozen
            </span>
        </template>
    </div>
</template>
