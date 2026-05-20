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
    <div class="bg-white rounded-xl p-6 shadow-sm relative"
         :class="side === 'A' ? 'border-2 border-[var(--primary)]' : 'border-2 border-[var(--accent)]'">

        <span v-if="isWinner"
              class="absolute top-4 right-4 text-xs font-semibold px-2.5 py-1 rounded-full text-white"
              :class="side === 'A' ? 'bg-[var(--primary)]' : 'bg-[var(--accent)]'">
            🏆 Winnaar
        </span>

        <p class="text-xs font-semibold uppercase tracking-widest mb-3"
           :class="side === 'A' ? 'text-[var(--primary)]' : 'text-[var(--accent)]'">
            {{ label }}
        </p>

        <template v-if="compareType === 'parties' && party">
            <p v-if="party.description" class="text-sm text-[#374151] leading-relaxed mb-4 line-clamp-3">
                {{ party.description }}
            </p>
            <div class="flex flex-col gap-2 text-sm">
                <div v-if="party.leader" class="flex justify-between">
                    <span class="text-[#6b7280]">Lijsttrekker</span>
                    <span class="font-medium text-[#111827]">{{ party.leader }}</span>
                </div>
                <div v-if="party.foundingYear" class="flex justify-between">
                    <span class="text-[#6b7280]">Opgericht</span>
                    <span class="font-medium text-[#111827]">{{ party.foundingYear }}</span>
                </div>
                <div v-if="party.headquarters" class="flex justify-between">
                    <span class="text-[#6b7280]">Hoofdkantoor</span>
                    <span class="font-medium text-[#111827]">{{ party.headquarters }}</span>
                </div>
                <div class="flex justify-between pt-2 border-t border-gray-100 mt-1">
                    <span class="text-[#6b7280]">Stemmen ({{ scopeLabel }})</span>
                    <span class="font-bold text-base"
                          :class="side === 'A' ? 'text-[var(--primary)]' : 'text-[var(--accent)]'">
                        {{ formatNumber(votes) }}
                    </span>
                </div>
            </div>
            <div v-if="party.ideologies?.length" class="flex flex-wrap gap-1.5 mt-4">
                <span v-for="tag in party.ideologies" :key="tag"
                      class="px-2 py-0.5 text-xs rounded-full"
                      :class="side === 'A' ? 'bg-[var(--primary)]/10 text-[var(--primary)]' : 'bg-[var(--accent)]/15 text-[#8a7040]'">
                    {{ tag }}
                </span>
            </div>
        </template>

        <template v-else-if="compareType === 'candidates' && candidate">
            <div class="flex flex-col gap-2 text-sm">
                <div v-if="candidate.partyName" class="flex justify-between">
                    <span class="text-[#6b7280]">Partij</span>
                    <span class="font-medium text-[#111827]">{{ candidate.partyName }}</span>
                </div>
                <div v-if="candidate.listPosition" class="flex justify-between">
                    <span class="text-[#6b7280]">Lijstpositie</span>
                    <span class="font-medium text-[#111827]">#{{ candidate.listPosition }}</span>
                </div>
                <div v-if="candidate.gender" class="flex justify-between">
                    <span class="text-[#6b7280]">Geslacht</span>
                    <span class="font-medium text-[#111827]">
                        {{ candidate.gender === 'male' ? 'Man' : candidate.gender === 'female' ? 'Vrouw' : candidate.gender }}
                    </span>
                </div>
                <div v-if="candidate.locality" class="flex justify-between">
                    <span class="text-[#6b7280]">Woonplaats</span>
                    <span class="font-medium text-[#111827]">{{ candidate.locality }}</span>
                </div>
                <div class="flex justify-between pt-2 border-t border-gray-100 mt-1">
                    <span class="text-[#6b7280]">Stemmen ({{ scopeLabel }})</span>
                    <span class="font-bold text-base"
                          :class="side === 'A' ? 'text-[var(--primary)]' : 'text-[var(--accent)]'">
                        {{ formatNumber(votes) }}
                    </span>
                </div>
            </div>
            <span v-if="candidate.elected"
                  class="inline-flex items-center gap-1 text-xs px-2.5 py-1 rounded-full bg-green-100 text-green-700 font-medium mt-4">
                ✓ Gekozen
            </span>
        </template>
    </div>
</template>
