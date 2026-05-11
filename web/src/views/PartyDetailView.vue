<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import type { Candidate, Party } from '@/types'
import { getCandidatesByParty } from '@/services/candidateService'
import { getParty } from '@/services/partyService'
import CandidatesTable from '@/components/parties/CandidatesTable.vue'
import AlertBannerComponent from '@/components/AlertBannerComponent.vue'
import InfoCardComponent from '@/components/InfoCardComponent.vue'
import TagListComponent from '@/components/TagListComponent.vue'
import StatusBadgeComponent from '@/components/StatusBadgeComponent.vue'
import PartyTimelineComponent from '@/components/parties/PartyTimelineComponent.vue'

type CandidateWithHistory = Candidate & {
  result2023?: number
  result2021?: number
}

const props = defineProps<{ id: string }>()
const ELECTION_ID = 'TK2023'

const party = ref<Party | null>(null)
const candidates = ref<CandidateWithHistory[]>([])
const loading = ref(false)
const error = ref<string | null>(null)

const onLogoError = (event: Event) => {
  ;(event.target as HTMLImageElement).src = '/favicon.ico'
}

const visibleCandidates = computed(() =>
  [...candidates.value].sort((a, b) => {
    const aRank = a.ranking ?? Number.MAX_SAFE_INTEGER
    const bRank = b.ranking ?? Number.MAX_SAFE_INTEGER
    return aRank !== bRank ? aRank - bRank : (a.listPosition ?? 0) - (b.listPosition ?? 0)
  }),
)

const factsItems = computed(() => [
  { label: 'Verkiezing',    value: party.value?.electionId },
  { label: 'Kandidaten',   value: visibleCandidates.value.length },
  { label: 'Status',       value: party.value?.elected ? 'Gekozen' : 'Niet gekozen',
    valueClass: party.value?.elected ? 'text-green-600' : '' },
  { label: 'Opgericht',    value: party.value?.foundingYear,  hidden: !party.value?.foundingYear },
  { label: 'Leider',       value: party.value?.leader,        hidden: !party.value?.leader },
  { label: 'Hoofdkantoor', value: party.value?.headquarters,  hidden: !party.value?.headquarters },
])

async function loadParty() {
  loading.value = true
  error.value = null
  try {
    const [partyResponse, candidateResponse] = await Promise.all([
      getParty(ELECTION_ID, props.id),
      getCandidatesByParty(ELECTION_ID, props.id),
    ])
    party.value = partyResponse

    let candidates2021: Candidate[] = []
    try { candidates2021 = await getCandidatesByParty('TK2021', props.id) } catch {}

    candidates.value = candidateResponse.map((cand2023) => {
      const match2021 = candidates2021.find(
        (c) => (c.firstName === cand2023.firstName && c.lastName === cand2023.lastName) ||
                c.listPosition === cand2023.listPosition,
      )
      return { ...cand2023, result2023: cand2023.nationalVotes, result2021: match2021?.nationalVotes }
    })
  } catch {
    error.value = 'Kon partijdetails niet laden. Probeer het later opnieuw.'
    party.value = null
    candidates.value = []
  } finally {
    loading.value = false
  }
}

watch(() => props.id, loadParty, { immediate: true })
</script>

<template>
  <!-- Hero banner -->
  <div class="bg-[#15365F] text-white px-6 py-10">
    <div class="max-w-6xl mx-auto flex items-center gap-8 max-md:flex-col max-md:text-center">

      <!-- Logo -->
      <div class="shrink-0 w-32 h-32 bg-white rounded-2xl flex items-center justify-center shadow-lg p-3 max-md:w-24 max-md:h-24">
        <img v-if="party?.logoUrl" class="max-w-full max-h-full object-contain"
             :src="party.logoUrl" :alt="party.name" @error="onLogoError" />
        <div v-else class="text-4xl text-[#15365F] font-bold select-none max-md:text-3xl">
          {{ (party?.name ?? props.id).charAt(0) }}
        </div>
      </div>

      <!-- Title + meta -->
      <div class="flex flex-col gap-2">
        <div v-if="loading" class="h-10 w-48 bg-white/20 rounded animate-pulse" />
        <h1 v-else class="text-4xl font-bold leading-tight m-0 max-md:text-3xl">
          {{ party?.name ?? props.id }}
        </h1>
        <div class="flex items-center gap-3 flex-wrap max-md:justify-center">
          <StatusBadgeComponent v-if="party" :elected="party.elected" variant="dark" />
          <span v-if="party?.electionId" class="text-white/50 text-sm">{{ party.electionId }}</span>
          <a v-if="party?.websiteUrl" :href="party.websiteUrl" target="_blank" rel="noopener noreferrer"
             class="text-sm text-[#C3A456] hover:text-[#d4b96a] transition-colors no-underline">
            Website →
          </a>
        </div>
      </div>
    </div>
  </div>

  <AlertBannerComponent v-if="loading" variant="loading" />
  <AlertBannerComponent v-else-if="error" variant="error" :message="error" />

  <template v-else-if="party">
    <div class="max-w-6xl mx-auto px-6 py-8">
      <div class="grid grid-cols-1 md:grid-cols-2 gap-4">

        <!-- Description -->
        <InfoCardComponent v-if="party.description" title="Over deze partij" class="md:col-span-2">
          <p class="text-[#111827] leading-relaxed m-0">{{ party.description }}</p>
        </InfoCardComponent>

        <!-- Facts -->
        <InfoCardComponent title="Feiten" :items="factsItems" />

        <!-- Ideology + position + website -->
        <InfoCardComponent title="" class="flex flex-col gap-4">
          <div v-if="party.politicalPosition">
            <h2 class="text-xs font-semibold uppercase tracking-widest text-[#6b7280] mb-2">Politieke positie</h2>
            <TagListComponent :tags="[party.politicalPosition]" color="blue" />
          </div>
          <div v-if="party.ideologies?.length">
            <h2 class="text-xs font-semibold uppercase tracking-widest text-[#6b7280] mb-2">Ideologie</h2>
            <TagListComponent :tags="party.ideologies" color="gold" />
          </div>
          <div v-if="party.websiteUrl" class="mt-auto pt-2">
            <a :href="party.websiteUrl" target="_blank" rel="noopener noreferrer"
               class="inline-flex items-center gap-1.5 px-4 py-2 bg-[#15365F] text-white text-sm font-medium rounded-lg no-underline hover:bg-[#1d4a80] transition-colors">
              Bezoek website →
            </a>
          </div>
        </InfoCardComponent>

      </div>
    </div>
    <div class="max-w-6xl mx-auto px-6 pb-6">
      <PartyTimelineComponent :party-name="party.name" />
    </div>

    <div class="border-t border-[#e5e7eb] max-w-6xl mx-auto px-6" />
  </template>

  <!-- Candidates table -->
  <div class="max-w-6xl mx-auto w-full py-8">
    <CandidatesTable :candidates="visibleCandidates" :loading="loading" :error="error" />
  </div>
</template>
