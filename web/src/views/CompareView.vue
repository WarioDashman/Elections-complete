<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import PageHeroComponent from '@/components/PageHeroComponent.vue'
import LoadingComponent from '@/components/LoadingComponent.vue'
import { getAllParties } from '@/services/partyService'
import { getAllCandidates } from '@/services/candidateService'
import { getAllConstituencies } from '@/services/constituencyService'
import { getAllMunicipalities } from '@/services/municipalityService'
import { getAllPollingStations } from '@/services/pollingStationService'
import { getVotesByConstituency, getVotesByMunicipality, getCandidateVotesByConstituency, getCandidateVotesByMunicipality, getVotesByPollingStation, getCandidateVotesByPollingStation } from '@/services/votesService'
import ChartComponent from '@/components/ChartComponent.vue'
import type { Party, Candidate, Constituency, Municipality, PollingStation } from '@/types'

// ─── data ────────────────────────────────────────────────────────────────────
const parties        = ref<Party[]>([])
const candidates     = ref<Candidate[]>([])
const constituencies = ref<Constituency[]>([])
const municipalities = ref<Municipality[]>([])
const pollingStations   = ref<PollingStation[]>([])
const loading        = ref(false)

// ─── selections ──────────────────────────────────────────────────────────────
const selectedYear   = ref('2023')
const compareType    = ref<'parties' | 'candidates'>('parties')

const partyA     = ref<Party | null>(null)
const partyB     = ref<Party | null>(null)
const candidateA = ref<Candidate | null>(null)
const candidateB = ref<Candidate | null>(null)

type Scope = 'national' | 'constituency' | 'municipality' | 'polling-station'
const scope                 = ref<Scope>('national')
const selectedConstituency  = ref<Constituency | null>(null)
const selectedMunicipality  = ref<Municipality | null>(null)
const selectedPollingStation = ref<PollingStation | null>(null)
const scopeVotes            = ref<Record<string, number> | null>(null)
const scopeLoading          = ref(false)
const scopeError            = ref(false)

const YEARS: (number | string)[] = ['all', '2023', '2021']
const ALL_YEARS = ['2023', '2021']

// ─── computed ─────────────────────────────────────────────────────────────────
// When 'all' is selected, vote data falls back to TK2023 (most recent)
const electionId = computed(() =>
    selectedYear.value === 'all' ? 'TK2023' : `TK${selectedYear.value}`
)

const bothSelected = computed(() =>
    compareType.value === 'parties'
        ? partyA.value && partyB.value
        : candidateA.value && candidateB.value,
)

const scopeReady = computed(() => {
    if (scope.value === 'national') return true
    if (scope.value === 'constituency') return !!selectedConstituency.value && !scopeLoading.value && !scopeError.value
    if (scope.value === 'municipality') return !!selectedMunicipality.value && !scopeLoading.value && !scopeError.value
    if (scope.value === 'polling-station') return !!selectedPollingStation.value && !scopeLoading.value && !scopeError.value
    return false
})

function partyVotesNational(party: Party): number {
    return candidates.value
        .filter((c) => c.partyName === party.name)
        .reduce((sum, c) => sum + (c.nationalVotes ?? 0), 0)
}

const votesA = computed((): number => {
    if (compareType.value === 'candidates') {
        if (!candidateA.value) return 0
        if (scope.value === 'national') return candidateA.value.nationalVotes ?? 0
        return scopeVotes.value?.[String(candidateA.value.id)] ?? 0
    }
    if (!partyA.value) return 0
    if (scope.value === 'national') return partyVotesNational(partyA.value)
    return scopeVotes.value?.[partyA.value.name] ?? 0
})

const votesB = computed((): number => {
    if (compareType.value === 'candidates') {
        if (!candidateB.value) return 0
        if (scope.value === 'national') return candidateB.value.nationalVotes ?? 0
        return scopeVotes.value?.[String(candidateB.value.id)] ?? 0
    }
    if (!partyB.value) return 0
    if (scope.value === 'national') return partyVotesNational(partyB.value)
    return scopeVotes.value?.[partyB.value.name] ?? 0
})

const labelA = computed(() =>
    compareType.value === 'candidates'
        ? candidateA.value ? `${candidateA.value.firstName} ${candidateA.value.lastName}` : 'A'
        : partyA.value?.name ?? 'A',
)
const labelB = computed(() =>
    compareType.value === 'candidates'
        ? candidateB.value ? `${candidateB.value.firstName} ${candidateB.value.lastName}` : 'B'
        : partyB.value?.name ?? 'B',
)

const scopeLabel = computed(() => {
    if (scope.value === 'constituency') return selectedConstituency.value?.name ?? 'Kieskring'
    if (scope.value === 'municipality') return selectedMunicipality.value?.name ?? 'Gemeente'
    if (scope.value === 'polling-station') return selectedPollingStation.value?.name ?? 'Stembureau'
    return 'Nationaal'
})

const winner = computed(() => {
    if (votesA.value === 0 && votesB.value === 0) return null
    if (votesA.value > votesB.value) return 'A'
    if (votesB.value > votesA.value) return 'B'
    return 'tie'
})

// ─── watchers ─────────────────────────────────────────────────────────────────
watch(electionId, () => {
    partyA.value = null; partyB.value = null
    candidateA.value = null; candidateB.value = null
    scopeVotes.value = null
    loadData()
})

watch(compareType, () => {
    partyA.value = null; partyB.value = null
    candidateA.value = null; candidateB.value = null
    scope.value = 'national'
    selectedConstituency.value = null
    selectedMunicipality.value = null
    selectedPollingStation.value = null
    scopeVotes.value = null
    scopeError.value = false
})

watch(scope, () => {
    selectedConstituency.value = null
    selectedMunicipality.value = null
    scopeVotes.value = null
    scopeError.value = false
})

watch(selectedConstituency, (c) => { if (c) loadScopeVotes() })
watch(selectedMunicipality, (m) => { if (m) loadScopeVotes() })
watch(selectedPollingStation, (ps) => { if (ps) loadScopeVotes() })
// ─── methods ──────────────────────────────────────────────────────────────────
async function loadData() {
    loading.value = true
    try {
        const yearsToLoad = selectedYear.value === 'all' ? ALL_YEARS : [String(selectedYear.value)]

        const [partyResults, candidateResults, co, m, p] = await Promise.all([
            Promise.all(yearsToLoad.map((y) => getAllParties(`TK${y}`))),
            Promise.all(yearsToLoad.map((y) => getAllCandidates(`TK${y}`))),
            getAllConstituencies(),
            getAllMunicipalities(),
            getAllPollingStations(),
        ])

        // Deduplicate by id when combining multiple years
        const seenP = new Set<number>()
        parties.value = partyResults.flat().filter((p) => {
            if (seenP.has(p.id)) return false
            seenP.add(p.id)
            return true
        })
        const seenC = new Set<number>()
        candidates.value = candidateResults.flat().filter((c) => {
            if (seenC.has(c.id)) return false
            seenC.add(c.id)
            return true
        })
        constituencies.value = co
        municipalities.value = m
        pollingStations.value = p
    } catch {
        console.error('Failed to load compare data')
    } finally {
        loading.value = false
    }
}

async function loadScopeVotes() {
    scopeLoading.value = true
    scopeError.value = false
    scopeVotes.value = null
    try {
        const isCandidate = compareType.value === 'candidates'
        if (scope.value === 'constituency' && selectedConstituency.value) {
            scopeVotes.value = isCandidate
                ? await getCandidateVotesByConstituency(electionId.value, selectedConstituency.value.name)
                : await getVotesByConstituency(electionId.value, selectedConstituency.value.name)
        } else if (scope.value === 'municipality' && selectedMunicipality.value) {
            scopeVotes.value = isCandidate
                ? await getCandidateVotesByMunicipality(electionId.value, selectedMunicipality.value.name)
                : await getVotesByMunicipality(electionId.value, selectedMunicipality.value.name)
        } else if (scope.value === 'polling-station' && selectedPollingStation.value) {
            scopeVotes.value = isCandidate
                ? await getCandidateVotesByPollingStation(electionId.value, selectedPollingStation.value.name)
                : await getVotesByPollingStation(electionId.value, selectedPollingStation.value.name)
        }
    } catch {
        scopeError.value = true
    } finally {
        scopeLoading.value = false
    }
}

onMounted(loadData)
</script>

<template>
    <!-- ── Header ───────────────────────────────────────────────────────────── -->
    <PageHeroComponent
        title="Vergelijk Resultaten"
        description="Vergelijk partijen of kandidaten naast elkaar — nationaal, per kieskring of per gemeente."
        :stat-value="loading ? '—' : parties.length"
        stat-label="Partijen"
        :selected-year="selectedYear"
        :years="YEARS"
        @select-year="(y) => { selectedYear = String(y) }"
    />

    <!-- ── Controls bar ───────────────────────────────────────────────────── -->
    <div class="sticky top-18 z-10 bg-white border-b border-gray-100 shadow-sm px-6 py-3">
        <div class="max-w-6xl mx-auto flex flex-wrap items-center gap-3">

            <!-- Compare type toggle -->
            <div class="flex items-center gap-1 bg-gray-100 rounded-lg p-1">
                <button
                    class="px-4 py-1.5 rounded-md text-sm font-medium transition-all cursor-pointer"
                    :class="compareType === 'parties' ? 'bg-white text-[#15365F] shadow-sm' : 'text-gray-500 hover:text-gray-700'"
                    @click="compareType = 'parties'"
                >
                    <i class="fas fa-flag mr-1.5 text-xs"></i>Partijen
                </button>
                <button
                    class="px-4 py-1.5 rounded-md text-sm font-medium transition-all cursor-pointer"
                    :class="compareType === 'candidates' ? 'bg-white text-[#15365F] shadow-sm' : 'text-gray-500 hover:text-gray-700'"
                    @click="compareType = 'candidates'"
                >
                    <i class="fas fa-user mr-1.5 text-xs"></i>Kandidaten
                </button>
            </div>
        </div>
    </div>

    <!-- ── Loading ────────────────────────────────────────────────────────── -->
    <LoadingComponent v-if="loading" size="lg" message="Gegevens laden…" />

    <template v-else>
        <div class="max-w-6xl mx-auto px-6 py-10 flex flex-col gap-8">

            <!-- ── Picker row ──────────────────────────────────────────────── -->
            <div class="grid grid-cols-1 md:grid-cols-[1fr_auto_1fr] gap-6 items-start">

                <!-- Side A -->
                <div class="bg-white border border-[#e5e7eb] rounded-xl p-6 shadow-sm">
                    <p class="text-xs font-semibold uppercase tracking-widest text-[#C3A456] mb-4">Optie A</p>

                    <!-- Party picker -->
                    <template v-if="compareType === 'parties'">
                        <select
                            :value="partyA?.id ?? ''"
                            class="w-full px-4 py-2.5 border border-[#d1d5db] rounded-lg text-sm bg-white text-[#111827] focus:outline-none focus:ring-2 focus:ring-[#15365F]/30 focus:border-[#15365F] cursor-pointer"
                            @change="partyA = parties.find(p => p.id === Number(($event.target as HTMLSelectElement).value)) ?? null"
                        >
                            <option value="" disabled>Kies een partij</option>
                            <option v-for="p in parties" :key="p.id" :value="p.id" :disabled="p.id === partyB?.id">{{ p.name }}</option>
                        </select>
                        <!-- Party info preview -->
                        <div v-if="partyA" class="mt-4 flex flex-col gap-1.5">
                            <span v-if="partyA.politicalPosition" class="inline-flex items-center gap-1 text-xs px-2.5 py-1 rounded-full bg-[#15365F]/10 text-[#15365F] w-fit font-medium">
                                {{ partyA.politicalPosition }}
                            </span>
                            <p v-if="partyA.leader" class="text-xs text-[#6b7280]"><i class="fas fa-user text-[#C3A456] mr-1"></i>{{ partyA.leader }}</p>
                            <p v-if="partyA.foundingYear" class="text-xs text-[#6b7280]"><i class="fas fa-calendar text-[#C3A456] mr-1"></i>Opgericht {{ partyA.foundingYear }}</p>
                        </div>
                    </template>

                    <!-- Candidate picker -->
                    <template v-else>
                        <select
                            :value="candidateA?.id ?? ''"
                            class="w-full px-4 py-2.5 border border-[#d1d5db] rounded-lg text-sm bg-white text-[#111827] focus:outline-none focus:ring-2 focus:ring-[#15365F]/30 focus:border-[#15365F] cursor-pointer"
                            @change="candidateA = candidates.find(c => c.id === Number(($event.target as HTMLSelectElement).value)) ?? null"
                        >
                            <option value="" disabled>Kies een kandidaat</option>
                            <option v-for="c in candidates" :key="c.id" :value="c.id" :disabled="c.id === candidateB?.id">
                                {{ c.firstName }} {{ c.lastName }} ({{ c.partyName }})
                            </option>
                        </select>
                        <div v-if="candidateA" class="mt-4 flex flex-col gap-1.5">
                            <p class="text-xs text-[#6b7280]"><i class="fas fa-flag text-[#C3A456] mr-1"></i>{{ candidateA.partyName }}</p>
                            <p v-if="candidateA.listPosition" class="text-xs text-[#6b7280]"><i class="fas fa-list-ol text-[#C3A456] mr-1"></i>Lijstpositie #{{ candidateA.listPosition }}</p>
                            <span v-if="candidateA.elected" class="inline-flex items-center gap-1 text-xs px-2.5 py-1 rounded-full bg-green-100 text-green-700 w-fit font-medium">
                                ✓ Gekozen
                            </span>
                        </div>
                    </template>
                </div>

                <!-- VS -->
                <div class="flex items-center justify-center md:pt-10">
                    <span class="text-2xl font-black text-[#15365F] bg-[#F0F4F8] rounded-full w-12 h-12 flex items-center justify-center border border-[#dde1e7]">
                        VS
                    </span>
                </div>

                <!-- Side B -->
                <div class="bg-white border border-[#e5e7eb] rounded-xl p-6 shadow-sm">
                    <p class="text-xs font-semibold uppercase tracking-widest text-[#C3A456] mb-4">Optie B</p>

                    <template v-if="compareType === 'parties'">
                        <select
                            :value="partyB?.id ?? ''"
                            class="w-full px-4 py-2.5 border border-[#d1d5db] rounded-lg text-sm bg-white text-[#111827] focus:outline-none focus:ring-2 focus:ring-[#15365F]/30 focus:border-[#15365F] cursor-pointer"
                            @change="partyB = parties.find(p => p.id === Number(($event.target as HTMLSelectElement).value)) ?? null"
                        >
                            <option value="" disabled>Kies een partij</option>
                            <option v-for="p in parties" :key="p.id" :value="p.id" :disabled="p.id === partyA?.id">{{ p.name }}</option>
                        </select>
                        <div v-if="partyB" class="mt-4 flex flex-col gap-1.5">
                            <span v-if="partyB.politicalPosition" class="inline-flex items-center gap-1 text-xs px-2.5 py-1 rounded-full bg-[#C3A456]/15 text-[#8a7040] w-fit font-medium">
                                {{ partyB.politicalPosition }}
                            </span>
                            <p v-if="partyB.leader" class="text-xs text-[#6b7280]"><i class="fas fa-user text-[#C3A456] mr-1"></i>{{ partyB.leader }}</p>
                            <p v-if="partyB.foundingYear" class="text-xs text-[#6b7280]"><i class="fas fa-calendar text-[#C3A456] mr-1"></i>Opgericht {{ partyB.foundingYear }}</p>
                        </div>
                    </template>

                    <template v-else>
                        <select
                            :value="candidateB?.id ?? ''"
                            class="w-full px-4 py-2.5 border border-[#d1d5db] rounded-lg text-sm bg-white text-[#111827] focus:outline-none focus:ring-2 focus:ring-[#15365F]/30 focus:border-[#15365F] cursor-pointer"
                            @change="candidateB = candidates.find(c => c.id === Number(($event.target as HTMLSelectElement).value)) ?? null"
                        >
                            <option value="" disabled>Kies een kandidaat</option>
                            <option v-for="c in candidates" :key="c.id" :value="c.id" :disabled="c.id === candidateA?.id">
                                {{ c.firstName }} {{ c.lastName }} ({{ c.partyName }})
                            </option>
                        </select>
                        <div v-if="candidateB" class="mt-4 flex flex-col gap-1.5">
                            <p class="text-xs text-[#6b7280]"><i class="fas fa-flag text-[#C3A456] mr-1"></i>{{ candidateB.partyName }}</p>
                            <p v-if="candidateB.listPosition" class="text-xs text-[#6b7280]"><i class="fas fa-list-ol text-[#C3A456] mr-1"></i>Lijstpositie #{{ candidateB.listPosition }}</p>
                            <span v-if="candidateB.elected" class="inline-flex items-center gap-1 text-xs px-2.5 py-1 rounded-full bg-green-100 text-green-700 w-fit font-medium">
                                ✓ Gekozen
                            </span>
                        </div>
                    </template>
                </div>
            </div>

            <!-- ── Scope selector ──────────────────────────────────────────── -->
            <template v-if="bothSelected">
                <div class="flex flex-col gap-4">
                    <div class="flex items-center gap-2 flex-wrap">
                        <span class="text-xs font-semibold uppercase tracking-widest text-[#6b7280]">Scope</span>
                        <div class="flex items-center gap-1 bg-gray-100 rounded-lg p-1">
                            <button
                                class="px-4 py-1.5 rounded-md text-sm font-medium transition-all cursor-pointer"
                                :class="scope === 'national' ? 'bg-white text-[#15365F] shadow-sm' : 'text-gray-500 hover:text-gray-700'"
                                @click="scope = 'national'"
                            >
                                <i class="fas fa-globe mr-1.5 text-xs"></i>Nationaal
                            </button>
                            <button
                                class="px-4 py-1.5 rounded-md text-sm font-medium transition-all cursor-pointer"
                                :class="scope === 'constituency' ? 'bg-white text-[#15365F] shadow-sm' : 'text-gray-500 hover:text-gray-700'"
                                @click="scope = 'constituency'"
                            >
                                <i class="fas fa-map mr-1.5 text-xs"></i>Kieskring
                            </button>
                            <button
                                class="px-4 py-1.5 rounded-md text-sm font-medium transition-all cursor-pointer"
                                :class="scope === 'municipality' ? 'bg-white text-[#15365F] shadow-sm' : 'text-gray-500 hover:text-gray-700'"
                                @click="scope = 'municipality'"
                            >
                                <i class="fas fa-city mr-1.5 text-xs"></i>Gemeente
                            </button>
                            <button
                                class="px-4 py-1.5 rounded-md text-sm font-medium transition-all cursor-pointer"
                                :class="scope === 'polling-station' ? 'bg-white text-[#15365F] shadow-sm' : 'text-gray-500 hover:text-gray-700'"
                                @click="scope = 'polling-station'"
                            >
                                <i class="fas fa-vote-yea mr-1.5 text-xs"></i>Stembureau
                            </button>
                        </div>
                    </div>

                    <!-- Region picker -->
                    <div v-if="scope === 'constituency'" class="max-w-sm">
                        <select
                            :value="selectedConstituency?.id ?? ''"
                            class="w-full px-4 py-2.5 border border-[#d1d5db] rounded-lg text-sm bg-white text-[#111827] focus:outline-none focus:ring-2 focus:ring-[#15365F]/30 focus:border-[#15365F] cursor-pointer"
                            @change="selectedConstituency = constituencies.find(c => c.id === Number(($event.target as HTMLSelectElement).value)) ?? null"
                        >
                            <option value="" disabled>Kies een kieskring</option>
                            <option v-for="c in constituencies" :key="c.id" :value="c.id">{{ c.name }}</option>
                        </select>
                    </div>

                    <div v-if="scope === 'municipality'" class="max-w-sm">
                        <select
                            :value="selectedMunicipality?.id ?? ''"
                            class="w-full px-4 py-2.5 border border-[#d1d5db] rounded-lg text-sm bg-white text-[#111827] focus:outline-none focus:ring-2 focus:ring-[#15365F]/30 focus:border-[#15365F] cursor-pointer"
                            @change="selectedMunicipality = municipalities.find(m => m.id === Number(($event.target as HTMLSelectElement).value)) ?? null"
                        >
                            <option value="" disabled>Kies een gemeente</option>
                            <option v-for="m in municipalities" :key="m.id" :value="m.id">{{ m.name }}</option>
                        </select>
                    </div>

                    <div v-if="scope === 'polling-station'" class="max-w-sm">
                        <select
                            :value="selectedPollingStation?.id ?? ''"
                            class="w-full px-4 py-2.5 border border-[#d1d5db] rounded-lg text-sm bg-white text-[#111827] focus:outline-none focus:ring-2 focus:ring-[#15365F]/30 focus:border-[#15365F] cursor-pointer"
                            @change="selectedPollingStation = pollingStations.find(ps => ps.id === Number(($event.target as HTMLSelectElement).value)) ?? null"
                        >
                            <option value="" disabled>Kies een stembureau</option>
                            <option v-for="ps in pollingStations" :key="ps.id" :value="ps.id">{{ ps.name }}</option>
                        </select>
                    </div>

                    <!-- Scope loading / error -->
                    <LoadingComponent v-if="scopeLoading" size="sm" message="Stemmen laden…" />
                    <p v-if="scopeError" class="text-sm text-red-500">Geen stemdata gevonden voor deze selectie.</p>
                </div>
            </template>

            <!-- ── Prompt to select both ───────────────────────────────────── -->
            <div
                v-if="!bothSelected"
                class="flex flex-col items-center justify-center py-16 text-center border border-dashed border-[#d1d5db] rounded-xl bg-[#f9fafb]"
            >
                <div class="text-4xl mb-4">⚖️</div>
                <p class="text-[#6b7280] text-sm">Selecteer twee {{ compareType === 'parties' ? 'partijen' : 'kandidaten' }} hierboven om de vergelijking te zien.</p>
            </div>

            <!-- ── Prompt to select scope region ──────────────────────────── -->
            <div
                v-else-if="scope !== 'national' && !selectedConstituency && !selectedMunicipality && !selectedPollingStation && !scopeLoading"
                class="flex flex-col items-center justify-center py-12 text-center border border-dashed border-[#d1d5db] rounded-xl bg-[#f9fafb]"
            >
                <p class="text-[#6b7280] text-sm">Kies een {{ scope === 'constituency' ? 'kieskring' : scope === 'municipality' ? 'gemeente' : scope === 'polling-station' ? 'stembureau' : '' }} hierboven om de regionale stemmen te zien.</p>
            </div>

            <!-- ── Comparison result ───────────────────────────────────────── -->
            <template v-else-if="bothSelected && scopeReady">

                <!-- Info cards side by side -->
                <div class="grid grid-cols-1 md:grid-cols-2 gap-4">

                    <!-- Card A -->
                    <div class="bg-white border-2 border-[#15365F] rounded-xl p-6 shadow-sm relative">
                        <span v-if="winner === 'A'" class="absolute top-4 right-4 text-xs font-semibold px-2.5 py-1 bg-[#15365F] text-white rounded-full">
                            🏆 Winnaar
                        </span>
                        <p class="text-xs font-semibold uppercase tracking-widest text-[#15365F] mb-3">{{ labelA }}</p>

                        <!-- Party details -->
                        <template v-if="compareType === 'parties' && partyA">
                            <p v-if="partyA.description" class="text-sm text-[#374151] leading-relaxed mb-4 line-clamp-3">{{ partyA.description }}</p>
                            <div class="flex flex-col gap-2 text-sm">
                                <div v-if="partyA.leader" class="flex justify-between">
                                    <span class="text-[#6b7280]">Lijsttrekker</span>
                                    <span class="font-medium text-[#111827]">{{ partyA.leader }}</span>
                                </div>
                                <div v-if="partyA.foundingYear" class="flex justify-between">
                                    <span class="text-[#6b7280]">Opgericht</span>
                                    <span class="font-medium text-[#111827]">{{ partyA.foundingYear }}</span>
                                </div>
                                <div v-if="partyA.headquarters" class="flex justify-between">
                                    <span class="text-[#6b7280]">Hoofdkantoor</span>
                                    <span class="font-medium text-[#111827]">{{ partyA.headquarters }}</span>
                                </div>
                                <div class="flex justify-between pt-2 border-t border-gray-100 mt-1">
                                    <span class="text-[#6b7280]">Stemmen ({{ scopeLabel }})</span>
                                    <span class="font-bold text-[#15365F] text-base">{{ votesA.toLocaleString('nl-NL') }}</span>
                                </div>
                            </div>
                            <div v-if="partyA.ideologies?.length" class="flex flex-wrap gap-1.5 mt-4">
                                <span v-for="tag in partyA.ideologies" :key="tag"
                                    class="px-2 py-0.5 bg-[#15365F]/10 text-[#15365F] text-xs rounded-full">
                                    {{ tag }}
                                </span>
                            </div>
                        </template>

                        <!-- Candidate details -->
                        <template v-else-if="compareType === 'candidates' && candidateA">
                            <div class="flex flex-col gap-2 text-sm">
                                <div v-if="candidateA.partyName" class="flex justify-between">
                                    <span class="text-[#6b7280]">Partij</span>
                                    <span class="font-medium text-[#111827]">{{ candidateA.partyName }}</span>
                                </div>
                                <div v-if="candidateA.listPosition" class="flex justify-between">
                                    <span class="text-[#6b7280]">Lijstpositie</span>
                                    <span class="font-medium text-[#111827]">#{{ candidateA.listPosition }}</span>
                                </div>
                                <div v-if="candidateA.gender" class="flex justify-between">
                                    <span class="text-[#6b7280]">Geslacht</span>
                                    <span class="font-medium text-[#111827]">{{ candidateA.gender === 'male' ? 'Man' : candidateA.gender === 'female' ? 'Vrouw' : candidateA.gender }}</span>
                                </div>
                                <div v-if="candidateA.locality" class="flex justify-between">
                                    <span class="text-[#6b7280]">Woonplaats</span>
                                    <span class="font-medium text-[#111827]">{{ candidateA.locality }}</span>
                                </div>
                                <div class="flex justify-between pt-2 border-t border-gray-100 mt-1">
                                    <span class="text-[#6b7280]">Stemmen (nationaal)</span>
                                    <span class="font-bold text-[#15365F] text-base">{{ votesA.toLocaleString('nl-NL') }}</span>
                                </div>
                            </div>
                            <span v-if="candidateA.elected" class="inline-flex items-center gap-1 text-xs px-2.5 py-1 rounded-full bg-green-100 text-green-700 font-medium mt-4">
                                ✓ Gekozen
                            </span>
                        </template>
                    </div>

                    <!-- Card B -->
                    <div class="bg-white border-2 border-[#C3A456] rounded-xl p-6 shadow-sm relative">
                        <span v-if="winner === 'B'" class="absolute top-4 right-4 text-xs font-semibold px-2.5 py-1 bg-[#C3A456] text-white rounded-full">
                            🏆 Winnaar
                        </span>
                        <p class="text-xs font-semibold uppercase tracking-widest text-[#C3A456] mb-3">{{ labelB }}</p>

                        <template v-if="compareType === 'parties' && partyB">
                            <p v-if="partyB.description" class="text-sm text-[#374151] leading-relaxed mb-4 line-clamp-3">{{ partyB.description }}</p>
                            <div class="flex flex-col gap-2 text-sm">
                                <div v-if="partyB.leader" class="flex justify-between">
                                    <span class="text-[#6b7280]">Lijsttrekker</span>
                                    <span class="font-medium text-[#111827]">{{ partyB.leader }}</span>
                                </div>
                                <div v-if="partyB.foundingYear" class="flex justify-between">
                                    <span class="text-[#6b7280]">Opgericht</span>
                                    <span class="font-medium text-[#111827]">{{ partyB.foundingYear }}</span>
                                </div>
                                <div v-if="partyB.headquarters" class="flex justify-between">
                                    <span class="text-[#6b7280]">Hoofdkantoor</span>
                                    <span class="font-medium text-[#111827]">{{ partyB.headquarters }}</span>
                                </div>
                                <div class="flex justify-between pt-2 border-t border-gray-100 mt-1">
                                    <span class="text-[#6b7280]">Stemmen ({{ scopeLabel }})</span>
                                    <span class="font-bold text-[#C3A456] text-base">{{ votesB.toLocaleString('nl-NL') }}</span>
                                </div>
                            </div>
                            <div v-if="partyB.ideologies?.length" class="flex flex-wrap gap-1.5 mt-4">
                                <span v-for="tag in partyB.ideologies" :key="tag"
                                    class="px-2 py-0.5 bg-[#C3A456]/15 text-[#8a7040] text-xs rounded-full">
                                    {{ tag }}
                                </span>
                            </div>
                        </template>

                        <template v-else-if="compareType === 'candidates' && candidateB">
                            <div class="flex flex-col gap-2 text-sm">
                                <div v-if="candidateB.partyName" class="flex justify-between">
                                    <span class="text-[#6b7280]">Partij</span>
                                    <span class="font-medium text-[#111827]">{{ candidateB.partyName }}</span>
                                </div>
                                <div v-if="candidateB.listPosition" class="flex justify-between">
                                    <span class="text-[#6b7280]">Lijstpositie</span>
                                    <span class="font-medium text-[#111827]">#{{ candidateB.listPosition }}</span>
                                </div>
                                <div v-if="candidateB.gender" class="flex justify-between">
                                    <span class="text-[#6b7280]">Geslacht</span>
                                    <span class="font-medium text-[#111827]">{{ candidateB.gender === 'male' ? 'Man' : candidateB.gender === 'female' ? 'Vrouw' : candidateB.gender }}</span>
                                </div>
                                <div v-if="candidateB.locality" class="flex justify-between">
                                    <span class="text-[#6b7280]">Woonplaats</span>
                                    <span class="font-medium text-[#111827]">{{ candidateB.locality }}</span>
                                </div>
                                <div class="flex justify-between pt-2 border-t border-gray-100 mt-1">
                                    <span class="text-[#6b7280]">Stemmen (nationaal)</span>
                                    <span class="font-bold text-[#C3A456] text-base">{{ votesB.toLocaleString('nl-NL') }}</span>
                                </div>
                            </div>
                            <span v-if="candidateB.elected" class="inline-flex items-center gap-1 text-xs px-2.5 py-1 rounded-full bg-green-100 text-green-700 font-medium mt-4">
                                ✓ Gekozen
                            </span>
                        </template>
                    </div>
                </div>

                <!-- Tie badge -->
                <div v-if="winner === 'tie'" class="text-center py-2">
                    <span class="text-sm text-[#6b7280] font-medium">🤝 Gelijkspel</span>
                </div>

                <!-- Bar chart -->
                <div class="bg-white border border-[#e5e7eb] rounded-xl p-6 shadow-sm">
                    <h2 class="text-xs font-semibold uppercase tracking-widest text-[#6b7280] mb-6">
                        Stemmen vergelijking — {{ scopeLabel }}
                    </h2>
                    <ChartComponent
                        :label-a="labelA"
                        :label-b="labelB"
                        :votes-a="votesA"
                        :votes-b="votesB"
                    />
                    <div class="flex items-center justify-center gap-8 mt-4">
                        <div class="flex items-center gap-2">
                            <span class="w-3 h-3 rounded-sm bg-[#15365F] shrink-0"></span>
                            <span class="text-sm text-[#374151] font-medium">{{ labelA }}</span>
                        </div>
                        <div class="flex items-center gap-2">
                            <span class="w-3 h-3 rounded-sm bg-[#C3A456] shrink-0"></span>
                            <span class="text-sm text-[#374151] font-medium">{{ labelB }}</span>
                        </div>
                    </div>
                </div>

            </template>
        </div>
    </template>
</template>
