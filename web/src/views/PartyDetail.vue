<script setup lang="ts">
import { computed, ref, watch } from 'vue'

import type { Candidate, Party } from '@/types'
import { getCandidatesByParty } from '@/services/candidateService'
import { getParty } from '@/services/partyService'
import CandidatesTable from '@/components/Election/CandidatesTable.vue'
import PartyLogo from '@/components/Election/PartyLogo.vue'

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

const logoUrl = computed(() => party.value?.logoUrl ?? '/favicon.ico')

const electedText = computed(() => {
  if (party.value == null) return ''
  return party.value.elected ? 'Gekozen' : 'Niet gekozen'
})

const visibleCandidates = computed(() =>
  [...candidates.value].sort((a, b) => {
    const aRank = a.ranking ?? Number.MAX_SAFE_INTEGER
    const bRank = b.ranking ?? Number.MAX_SAFE_INTEGER
    return aRank !== bRank ? aRank - bRank : (a.listPosition ?? 0) - (b.listPosition ?? 0)
  }),
)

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
    try {
      candidates2021 = await getCandidatesByParty('TK2021', props.id)
    } catch {
      // 2021 data optional
    }

    candidates.value = candidateResponse.map((cand2023) => {
      const match2021 = candidates2021.find(
        (c) =>
          (c.firstName === cand2023.firstName && c.lastName === cand2023.lastName) ||
          c.listPosition === cand2023.listPosition,
      )
      return {
        ...cand2023,
        result2023: cand2023.nationalVotes,
        result2021: match2021?.nationalVotes,
      }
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
  <main class="px-12 pt-8 pb-12 text-[#111827] max-md:px-4 max-md:pt-6 max-md:pb-10">
    <section class="grid grid-cols-[minmax(220px,320px)_1fr] gap-8 items-start max-md:grid-cols-1">
      <aside>
        <PartyLogo :name="party?.name ?? props.id" :logo-url="logoUrl">
          <div class="mt-3 text-center font-bold">{{ party?.name ?? props.id }}</div>
          <div v-if="party" class="mt-1 text-center text-[#4b5563] text-[0.95rem]">
            {{ electedText }}
          </div>
        </PartyLogo>
      </aside>

      <section class="border border-[#c7cbd1] bg-[#f6f7f9] px-6 py-5">
        <h1 class="text-4xl font-semibold mt-0 mb-4 max-md:text-3xl">
          {{ party?.name ?? props.id }}
        </h1>

        <div v-if="loading" class="text-[#6b7280]">Laden…</div>
        <div
          v-else-if="error"
          class="px-3 py-2.5 border-l-4 border-amber-400 bg-orange-50 text-red-800"
        >
          {{ error }}
        </div>
        <template v-else-if="party">
          <div class="mt-4">
            <h2 class="text-lg font-semibold mb-1.5">Status</h2>
            <p class="text-base leading-relaxed m-0">{{ electedText }}</p>
          </div>
          <div class="mt-4">
            <h2 class="text-lg font-semibold mb-1.5">Kieskring</h2>
            <p class="text-base leading-relaxed m-0">{{ party.electionId }}</p>
          </div>
          <div v-if="party.description" class="mt-4">
            <h2 class="text-lg font-semibold mb-1.5">Over deze partij</h2>
            <p class="text-base leading-relaxed m-0">{{ party.description }}</p>
          </div>
          <div v-if="party.websiteUrl" class="mt-4">
            <h2 class="text-lg font-semibold mb-1.5">Website</h2>
            <p class="text-base leading-relaxed m-0">
              <a
                :href="party.websiteUrl"
                target="_blank"
                rel="noopener noreferrer"
                class="text-blue-600 underline hover:text-blue-800"
              >
                {{ party.websiteUrl }}
              </a>
            </p>
          </div>
        </template>
      </section>
    </section>

    <CandidatesTable :candidates="visibleCandidates" :loading="loading" :error="error" />
  </main>
</template>
