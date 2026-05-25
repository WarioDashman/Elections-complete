<script setup lang="ts">
import type { Party, Candidate } from '@/types'
import { candidateDisplayName } from '@/utils/formatters'

const props = defineProps<{
    compareType: 'parties' | 'candidates'
    parties: Party[]
    candidates: Candidate[]
    selectedParty: Party | null
    selectedCandidate: Candidate | null
    disabledPartyId: number | null
    disabledCandidateId: number | null
    side: 'A' | 'B'
}>()

const emit = defineEmits<{
    'select-party': [Party | null]
    'select-candidate': [Candidate | null]
}>()

function onPartyChange(event: Event) {
    const id = Number((event.target as HTMLSelectElement).value)
    emit('select-party', props.parties.find(p => p.id === id) ?? null)
}

function onCandidateChange(event: Event) {
    const id = Number((event.target as HTMLSelectElement).value)
    emit('select-candidate', props.candidates.find(c => c.id === id) ?? null)
}
</script>

<template>
    <div class="bg-[var(--surface-card)] border border-[var(--color-border)] rounded-xl p-6 shadow-sm">
        <p class="text-xs font-semibold uppercase tracking-widest mb-4"
           :class="side === 'A' ? 'text-[var(--primary-text)]' : 'text-[var(--accent)]'">
            Optie {{ side }}
        </p>

        <template v-if="compareType === 'parties'">
            <select
                :value="selectedParty?.id ?? ''"
                class="w-full px-4 py-2.5 border border-[var(--input-border)] rounded-lg text-sm bg-[var(--input-bg)] text-[var(--color-heading)] focus:outline-none focus:ring-2 focus:ring-[var(--primary)]/30 focus:border-[var(--primary)] cursor-pointer"
                @change="onPartyChange"
            >
                <option value="" disabled>Kies een partij</option>
                <option v-for="p in parties" :key="p.id" :value="p.id" :disabled="p.id === disabledPartyId">{{ p.name }}</option>
            </select>
            <div v-if="selectedParty" class="mt-4 flex flex-col gap-1.5">
                <span v-if="selectedParty.politicalPosition"
                      class="inline-flex items-center gap-1 text-xs px-2.5 py-1 rounded-full w-fit font-medium"
                      :class="side === 'A' ? 'bg-[var(--primary-tint)] text-[var(--primary-text)]' : 'bg-[var(--accent)]/15 text-[var(--accent)]'">
                    {{ selectedParty.politicalPosition }}
                </span>
                <p v-if="selectedParty.leader" class="text-xs text-[var(--color-text-muted)]">
                    <i class="fas fa-user text-[var(--accent)] mr-1"></i>{{ selectedParty.leader }}
                </p>
                <p v-if="selectedParty.foundingYear" class="text-xs text-[var(--color-text-muted)]">
                    <i class="fas fa-calendar text-[var(--accent)] mr-1"></i>Opgericht {{ selectedParty.foundingYear }}
                </p>
            </div>
        </template>

        <template v-else>
            <select
                :value="selectedCandidate?.id ?? ''"
                class="w-full px-4 py-2.5 border border-[var(--input-border)] rounded-lg text-sm bg-[var(--input-bg)] text-[var(--color-heading)] focus:outline-none focus:ring-2 focus:ring-[var(--primary)]/30 focus:border-[var(--primary)] cursor-pointer"
                @change="onCandidateChange"
            >
                <option value="" disabled>Kies een kandidaat</option>
                <option v-for="c in candidates" :key="c.id" :value="c.id" :disabled="c.id === disabledCandidateId">
                    {{ candidateDisplayName(c) }} ({{ c.partyName }})
                </option>
            </select>
            <div v-if="selectedCandidate" class="mt-4 flex flex-col gap-1.5">
                <p class="text-xs text-[var(--color-text-muted)]">
                    <i class="fas fa-flag text-[var(--accent)] mr-1"></i>{{ selectedCandidate.partyName }}
                </p>
                <p v-if="selectedCandidate.listPosition" class="text-xs text-[var(--color-text-muted)]">
                    <i class="fas fa-list-ol text-[var(--accent)] mr-1"></i>Lijstpositie #{{ selectedCandidate.listPosition }}
                </p>
                <span v-if="selectedCandidate.elected"
                      class="inline-flex items-center gap-1 text-xs px-2.5 py-1 rounded-full bg-[var(--badge-elected-bg)] text-[var(--badge-elected-text)] w-fit font-medium">
                    ✓ Gekozen
                </span>
            </div>
        </template>
    </div>
</template>
