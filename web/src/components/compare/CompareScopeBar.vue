<script setup lang="ts">
import LoadingComponent from '@/components/LoadingComponent.vue'
import type { Constituency, Municipality, PollingStation } from '@/types'

type Scope = 'national' | 'constituency' | 'municipality' | 'pollingStation'

const props = defineProps<{
    modelValue: Scope
    constituencies: Constituency[]
    municipalities: Municipality[]
    pollingStations: PollingStation[]
    selectedConstituency: Constituency | null
    selectedMunicipality: Municipality | null
    selectedPollingStation: PollingStation | null
    loading: boolean
    error: boolean
}>()

const emit = defineEmits<{
    'update:modelValue': [Scope]
    'update:selectedConstituency': [Constituency | null]
    'update:selectedMunicipality': [Municipality | null]
    'update:selectedPollingStation': [PollingStation | null]
}>()

function onConstituencyChange(event: Event) {
    const id = Number((event.target as HTMLSelectElement).value)
    emit('update:selectedConstituency', props.constituencies.find(c => c.id === id) ?? null)
}

function onMunicipalityChange(event: Event) {
    const id = Number((event.target as HTMLSelectElement).value)
    emit('update:selectedMunicipality', props.municipalities.find(m => m.id === id) ?? null)
}

function onPollingStationChange(event: Event) {
    const id = Number((event.target as HTMLSelectElement).value)
    emit('update:selectedPollingStation', props.pollingStations.find(p => p.id === id) ?? null)
}
</script>

<template>
    <div class="flex flex-col gap-4">
        <div class="flex items-center gap-2 flex-wrap">
            <span class="text-xs font-semibold uppercase tracking-widest text-[var(--color-text-muted)]">Scope</span>
            <div class="flex items-center gap-1 bg-[var(--color-background-soft)] rounded-lg p-1">
                <button
                    class="px-4 py-1.5 rounded-md text-sm font-medium transition-all cursor-pointer"
                    :class="modelValue === 'national' ? 'bg-[var(--surface-card)] text-[var(--primary-text)] shadow-sm' : 'text-[var(--color-text-muted)] hover:text-[var(--color-text)]'"
                    @click="emit('update:modelValue', 'national')"
                >
                    <i class="fas fa-globe mr-1.5 text-xs"></i>Nationaal
                </button>
                <button
                    class="px-4 py-1.5 rounded-md text-sm font-medium transition-all cursor-pointer"
                    :class="modelValue === 'constituency' ? 'bg-[var(--surface-card)] text-[var(--primary-text)] shadow-sm' : 'text-[var(--color-text-muted)] hover:text-[var(--color-text)]'"
                    @click="emit('update:modelValue', 'constituency')"
                >
                    <i class="fas fa-map mr-1.5 text-xs"></i>Kieskring
                </button>
                <button
                    class="px-4 py-1.5 rounded-md text-sm font-medium transition-all cursor-pointer"
                    :class="modelValue === 'municipality' ? 'bg-[var(--surface-card)] text-[var(--primary-text)] shadow-sm' : 'text-[var(--color-text-muted)] hover:text-[var(--color-text)]'"
                    @click="emit('update:modelValue', 'municipality')"
                >
                    <i class="fas fa-city mr-1.5 text-xs"></i>Gemeente
                </button>
                <button
                    class="px-4 py-1.5 rounded-md text-sm font-medium transition-all cursor-pointer"
                    :class="modelValue === 'pollingStation' ? 'bg-[var(--surface-card)] text-[var(--primary-text)] shadow-sm' : 'text-[var(--color-text-muted)] hover:text-[var(--color-text)]'"
                    @click="emit('update:modelValue', 'pollingStation')"
                >
                    <i class="fas fa-vote-yea mr-1.5 text-xs"></i>Stembureau
                </button>
            </div>
        </div>

        <div v-if="modelValue === 'constituency'" class="max-w-sm">
            <select
                :value="selectedConstituency?.id ?? ''"
                class="w-full px-4 py-2.5 border border-[var(--input-border)] rounded-lg text-sm bg-[var(--input-bg)] text-[var(--color-heading)] focus:outline-none focus:ring-2 focus:ring-[var(--primary)]/30 focus:border-[var(--primary)] cursor-pointer"
                @change="onConstituencyChange"
            >
                <option value="" disabled>Kies een kieskring</option>
                <option v-for="c in constituencies" :key="c.id" :value="c.id">{{ c.name }}</option>
            </select>
        </div>

        <div v-if="modelValue === 'municipality'" class="max-w-sm">
            <select
                :value="selectedMunicipality?.id ?? ''"
                class="w-full px-4 py-2.5 border border-[var(--input-border)] rounded-lg text-sm bg-[var(--input-bg)] text-[var(--color-heading)] focus:outline-none focus:ring-2 focus:ring-[var(--primary)]/30 focus:border-[var(--primary)] cursor-pointer"
                @change="onMunicipalityChange"
            >
                <option value="" disabled>Kies een gemeente</option>
                <option v-for="m in municipalities" :key="m.id" :value="m.id">{{ m.name }}</option>
            </select>
        </div>

        <div v-if="modelValue === 'pollingStation'" class="max-w-sm">
            <select
                :value="selectedPollingStation?.id ?? ''"
                class="w-full px-4 py-2.5 border border-[var(--input-border)] rounded-lg text-sm bg-[var(--input-bg)] text-[var(--color-heading)] focus:outline-none focus:ring-2 focus:ring-[var(--primary)]/30 focus:border-[var(--primary)] cursor-pointer"
                @change="onPollingStationChange"
            >
                <option value="" disabled>Kies een stembureau</option>
                <option v-for="p in pollingStations" :key="p.id" :value="p.id">{{ p.name }}</option>
            </select>
        </div>

        <LoadingComponent v-if="loading" size="sm" message="Stemmen laden…" />
        <p v-if="error" class="text-sm text-red-500">Geen stemdata gevonden voor deze selectie.</p>
    </div>
</template>
