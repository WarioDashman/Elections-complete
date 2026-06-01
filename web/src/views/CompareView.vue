<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import PageHeroComponent from '@/components/PageHeroComponent.vue'
import LoadingComponent from '@/components/LoadingComponent.vue'
import ChartComponent from '@/components/ChartComponent.vue'
import ComparePickerCard from '@/components/compare/ComparePickerCard.vue'
import CompareScopeBar from '@/components/compare/CompareScopeBar.vue'
import CompareResultCard from '@/components/compare/CompareResultCard.vue'
import { usePartyStore } from '@/stores/partyStore'
import { useCandidateStore } from '@/stores/candidateStore'
import { getAllConstituencies } from '@/services/constituencyService'
import { getAllMunicipalities } from '@/services/municipalityService'
import { getAllPollingStations } from '@/services/pollingStationService'
import { getVotesByConstituency, getVotesByMunicipality, getCandidateVotesByConstituency, getCandidateVotesByMunicipality, getVotesByPollingStation, getCandidateVotesByPollingStation } from '@/services/votesService'
import type { Party, Candidate, Constituency, Municipality, PollingStation } from '@/types'
import { ELECTION_YEARS_WITH_ALL, ELECTION_YEARS } from '@/utils/constants'
import { candidateDisplayName } from '@/utils/formatters'

const partyStore     = usePartyStore()
const candidateStore = useCandidateStore()

const parties        = ref<Party[]>([])
const candidates     = ref<Candidate[]>([])
const constituencies = ref<Constituency[]>([])
const municipalities = ref<Municipality[]>([])
const pollingStations = ref<PollingStation[]>([])
const loading        = ref(false)
const loadError      = ref(false)

const selectedYear   = ref('2023')
const compareType    = ref<'parties' | 'candidates'>('parties')

const partyA     = ref<Party | null>(null)
const partyB     = ref<Party | null>(null)
const candidateA = ref<Candidate | null>(null)
const candidateB = ref<Candidate | null>(null)

type Scope = 'national' | 'constituency' | 'municipality' | 'pollingStation'
const scope                 = ref<Scope>('national')
const selectedConstituency  = ref<Constituency | null>(null)
const selectedMunicipality  = ref<Municipality | null>(null)
const selectedPollingStation = ref<PollingStation | null>(null)
const scopeVotes            = ref<Record<string, number> | null>(null)
const scopeLoading          = ref(false)
const scopeError            = ref(false)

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
    if (scope.value === 'pollingStation') return !!selectedPollingStation.value && !scopeLoading.value && !scopeError.value
    return false
})

const votesA = computed((): number => {
    if (compareType.value === 'candidates') {
        if (!candidateA.value) return 0
        if (scope.value === 'national') return candidateA.value.nationalVotes ?? 0
        return scopeVotes.value?.[String(candidateA.value.id)] ?? 0
    }
    if (!partyA.value) return 0
    if (scope.value === 'national') return partyA.value.nationalVotes ?? 0
    return scopeVotes.value?.[partyA.value.name] ?? 0
})

const votesB = computed((): number => {
    if (compareType.value === 'candidates') {
        if (!candidateB.value) return 0
        if (scope.value === 'national') return candidateB.value.nationalVotes ?? 0
        return scopeVotes.value?.[String(candidateB.value.id)] ?? 0
    }
    if (!partyB.value) return 0
    if (scope.value === 'national') return partyB.value.nationalVotes ?? 0
    return scopeVotes.value?.[partyB.value.name] ?? 0
})

const labelA = computed(() =>
    compareType.value === 'candidates'
        ? candidateA.value ? candidateDisplayName(candidateA.value, 'A') : 'A'
        : partyA.value?.name ?? 'A',
)
const labelB = computed(() =>
    compareType.value === 'candidates'
        ? candidateB.value ? candidateDisplayName(candidateB.value, 'B') : 'B'
        : partyB.value?.name ?? 'B',
)

const scopeLabel = computed(() => {
    if (scope.value === 'constituency') return selectedConstituency.value?.name ?? 'Kieskring'
    if (scope.value === 'municipality') return selectedMunicipality.value?.name ?? 'Gemeente'
    if (scope.value === 'pollingStation') return selectedPollingStation.value?.name ?? 'Stembureau'
    return 'Nationaal'
})

const winner = computed(() => {
    if (!bothSelected.value) return null
    if (votesA.value > votesB.value) return 'A'
    if (votesB.value > votesA.value) return 'B'
    return 'tie'
})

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
    selectedPollingStation.value = null
    scopeVotes.value = null
    scopeError.value = false
})

watch(selectedConstituency, (c) => { if (c) loadScopeVotes() })
watch(selectedMunicipality, (m) => { if (m) loadScopeVotes() })
watch(selectedPollingStation, (ps) => { if (ps) loadScopeVotes() })

async function loadData() {
    loading.value = true
    loadError.value = false
    try {
        const yearsToLoad = selectedYear.value === 'all' ? ELECTION_YEARS : [String(selectedYear.value)]

        await Promise.all([
            Promise.all(yearsToLoad.map((y) => partyStore.fetchParties(`TK${y}`))),
            Promise.all(yearsToLoad.map((y) => candidateStore.fetchAllCandidates(`TK${y}`))),
            constituencies.value.length === 0 ? getAllConstituencies().then(v => { constituencies.value = v }) : Promise.resolve(),
            municipalities.value.length === 0 ? getAllMunicipalities().then(v => { municipalities.value = v }) : Promise.resolve(),
            pollingStations.value.length === 0 ? getAllPollingStations().then(v => { pollingStations.value = v }) : Promise.resolve(),
        ])

        const seenP = new Set<number>()
        parties.value = yearsToLoad.flatMap((y) => partyStore.getParties(`TK${y}`)).filter((p) => {
            if (seenP.has(p.id)) return false
            seenP.add(p.id)
            return true
        })
        const seenC = new Set<number>()
        candidates.value = yearsToLoad.flatMap((y) => candidateStore.getCandidates(`TK${y}`)).filter((c) => {
            if (seenC.has(c.id)) return false
            seenC.add(c.id)
            return true
        })
    } catch {
        loadError.value = true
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
        } else if (scope.value === 'pollingStation' && selectedPollingStation.value) {
            scopeVotes.value = isCandidate
                ? await getCandidateVotesByPollingStation(electionId.value, String(selectedPollingStation.value.id))
                : await getVotesByPollingStation(electionId.value, String(selectedPollingStation.value.id))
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
    <PageHeroComponent
        title="Vergelijk Resultaten"
        icon="fas fa-scale-balanced"
        description="Vergelijk partijen of kandidaten naast elkaar — nationaal, per kieskring of per gemeente."
        :stat-value="loading ? '—' : parties.length"
        stat-label="Partijen"
        :selected-year="selectedYear"
        :years="ELECTION_YEARS_WITH_ALL"
        @select-year="(y) => { selectedYear = String(y) }"
    />

    <div class="sticky top-20 z-10 bg-[var(--surface-card)] border-b border-[var(--color-border)] shadow-sm px-6 py-3">
        <div class="max-w-6xl mx-auto flex flex-wrap items-center gap-3">
            <div class="flex items-center gap-1 bg-[var(--color-background-soft)] rounded-lg p-1">
                <button
                    class="px-4 py-1.5 rounded-md text-sm font-medium transition-all cursor-pointer"
                    :class="compareType === 'parties' ? 'bg-[var(--surface-card)] text-[var(--primary-text)] shadow-sm' : 'text-[var(--color-text-muted)] hover:text-[var(--color-text)]'"
                    @click="compareType = 'parties'"
                >
                    <i class="fas fa-flag mr-1.5 text-xs"></i>Partijen
                </button>
                <button
                    class="px-4 py-1.5 rounded-md text-sm font-medium transition-all cursor-pointer"
                    :class="compareType === 'candidates' ? 'bg-[var(--surface-card)] text-[var(--primary-text)] shadow-sm' : 'text-[var(--color-text-muted)] hover:text-[var(--color-text)]'"
                    @click="compareType = 'candidates'"
                >
                    <i class="fas fa-user mr-1.5 text-xs"></i>Kandidaten
                </button>
            </div>
        </div>
    </div>

    <LoadingComponent v-if="loading" size="lg" message="Gegevens laden…" />

    <div v-else-if="loadError" class="max-w-6xl mx-auto px-6 py-16 text-center">
        <p class="text-red-500 text-sm">Er is iets misgegaan bij het laden van de gegevens. Probeer de pagina te vernieuwen.</p>
    </div>

    <template v-else>
        <div class="w-full max-w-6xl mx-auto px-6 py-10 flex flex-col gap-8">

            <div class="grid grid-cols-1 md:grid-cols-[1fr_auto_1fr] gap-6 items-start">
                <ComparePickerCard
                    side="A"
                    :compare-type="compareType"
                    :parties="parties"
                    :candidates="candidates"
                    :selected-party="partyA"
                    :selected-candidate="candidateA"
                    :disabled-party-id="partyB?.id ?? null"
                    :disabled-candidate-id="candidateB?.id ?? null"
                    @select-party="partyA = $event"
                    @select-candidate="candidateA = $event"
                />

                <div class="flex items-center justify-center md:pt-10">
                    <span class="text-2xl font-black text-[var(--primary-text)] bg-[var(--surface)] rounded-full w-12 h-12 flex items-center justify-center border border-[var(--color-border)]">
                        VS
                    </span>
                </div>

                <ComparePickerCard
                    side="B"
                    :compare-type="compareType"
                    :parties="parties"
                    :candidates="candidates"
                    :selected-party="partyB"
                    :selected-candidate="candidateB"
                    :disabled-party-id="partyA?.id ?? null"
                    :disabled-candidate-id="candidateA?.id ?? null"
                    @select-party="partyB = $event"
                    @select-candidate="candidateB = $event"
                />
            </div>

            <CompareScopeBar
                v-if="bothSelected"
                v-model="scope"
                :constituencies="constituencies"
                :municipalities="municipalities"
                :polling-stations="pollingStations"
                v-model:selected-constituency="selectedConstituency"
                v-model:selected-municipality="selectedMunicipality"
                v-model:selected-polling-station="selectedPollingStation"
                :loading="scopeLoading"
                :error="scopeError"
            />

            <div
                v-if="!bothSelected"
                class="flex flex-col items-center justify-center py-16 text-center border border-dashed border-[var(--color-border-hover)] rounded-xl bg-[var(--surface)]"
            >
                <div class="text-4xl mb-4">⚖️</div>
                <p class="text-[var(--color-text-muted)] text-sm">Selecteer twee {{ compareType === 'parties' ? 'partijen' : 'kandidaten' }} hierboven om de vergelijking te zien.</p>
            </div>

            <div
                v-else-if="scope !== 'national' && !selectedConstituency && !selectedMunicipality && !selectedPollingStation && !scopeLoading"
                class="flex flex-col items-center justify-center py-12 text-center border border-dashed border-[var(--color-border-hover)] rounded-xl bg-[var(--surface)]"
            >
               <p class="text-[var(--color-text-muted)] text-sm">Kies een {{ scope === 'constituency' ? 'kieskring' : scope === 'municipality' ? 'gemeente' : 'stembureau' }} hierboven om de regionale stemmen te zien.</p>
            </div>

            <template v-else-if="bothSelected && scopeReady">
                <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <CompareResultCard
                        side="A"
                        :compare-type="compareType"
                        :party="partyA"
                        :candidate="candidateA"
                        :votes="votesA"
                        :label="labelA"
                        :scope-label="scopeLabel"
                        :is-winner="winner === 'A'"
                    />
                    <CompareResultCard
                        side="B"
                        :compare-type="compareType"
                        :party="partyB"
                        :candidate="candidateB"
                        :votes="votesB"
                        :label="labelB"
                        :scope-label="scopeLabel"
                        :is-winner="winner === 'B'"
                    />
                </div>

                <div v-if="winner === 'tie'" class="text-center py-2">
                    <span class="text-sm text-[var(--color-text-muted)] font-medium">🤝 Gelijkspel</span>
                </div>

                <div class="bg-[var(--surface-card)] border border-[var(--color-border)] rounded-xl p-6 shadow-sm">
                    <h2 class="text-xs font-semibold uppercase tracking-widest text-[var(--color-text-muted)] mb-6">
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
                            <span class="w-3 h-3 rounded-sm bg-[var(--primary)] shrink-0"></span>
                            <span class="text-sm text-[var(--color-text)] font-medium">{{ labelA }}</span>
                        </div>
                        <div class="flex items-center gap-2">
                            <span class="w-3 h-3 rounded-sm bg-[var(--accent)] shrink-0"></span>
                            <span class="text-sm text-[var(--color-text)] font-medium">{{ labelB }}</span>
                        </div>
                    </div>
                </div>
            </template>

        </div>
    </template>
</template>
