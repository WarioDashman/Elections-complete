<script setup lang="ts">
import type { Candidate } from '@/types'

type CandidateWithHistory = Candidate & {
  result2023?: number
  result2021?: number
}

defineProps<{
  candidates: CandidateWithHistory[]
  loading: boolean
  error: string | null
}>()

function fullName(candidate: CandidateWithHistory) {
  return (
    [candidate.firstName, candidate.lastName].filter(Boolean).join(' ').trim() ||
    `Kandidaat ${candidate.listPosition}`
  )
}

function formatVotes(votes?: number) {
  return typeof votes === 'number' ? votes.toLocaleString('nl-NL') : '—'
}
</script>

<template>
  <section class="mt-8 px-6 pb-6">
    <div class="flex items-center justify-between gap-3 mb-3.5">
      <h2 class="text-[22px] font-semibold m-0">Kandidatenlijst</h2>
      <span v-if="loading" class="text-[#6b7280] text-[0.95rem]">Laden…</span>
    </div>

    <p
      v-if="error"
      class="mb-3.5 px-3 py-2.5 border-l-4 border-amber-400 bg-orange-50 text-red-800"
    >
      {{ error }}
    </p>

    <table class="w-full border-collapse">
      <thead>
        <tr>
          <th class="text-left px-2.5 py-3 border-b border-[#dde1e7] font-semibold">Positie</th>
          <th class="text-left px-2.5 py-3 border-b border-[#dde1e7] font-semibold">Naam</th>
          <th class="text-right px-2.5 py-3 border-b border-[#dde1e7] font-semibold">Resultaat 2023</th>
          <th class="text-right px-2.5 py-3 border-b border-[#dde1e7] font-semibold">Resultaat 2021</th>
        </tr>
      </thead>

      <tbody>
        <tr v-for="candidate in candidates" :key="candidate.id" class="hover:bg-gray-50">
          <td class="px-2.5 py-3 border-b border-[#dde1e7]">{{ candidate.listPosition }}</td>
          <td class="px-2.5 py-3 border-b border-[#dde1e7]">
            <div class="font-semibold">{{ fullName(candidate) }}</div>
            <div v-if="candidate.ranking" class="mt-0.5 text-[#6b7280] text-[0.9rem]">
              Rang: {{ candidate.ranking }}
            </div>
          </td>
          <td class="text-right px-2.5 py-3 border-b border-[#dde1e7] tabular-nums">
            {{ formatVotes(candidate.result2023 ?? candidate.nationalVotes) }}
          </td>
          <td class="text-right px-2.5 py-3 border-b border-[#dde1e7] tabular-nums">
            {{ formatVotes(candidate.result2021) }}
          </td>
        </tr>

        <tr v-if="!loading && candidates.length === 0">
          <td colspan="4" class="px-2.5 py-3 text-[#5b6472]">
            Geen kandidaten gevonden voor deze partij.
          </td>
        </tr>
      </tbody>
    </table>

    <p class="mt-3.5 text-[#6b7280] text-[0.95rem]">
      De kandidaten worden gesorteerd op basis van de resultaten uit 2023. Beide jaren (2021 en
      2023) tonen de totale nationale stemmen per kandidaat.
    </p>
  </section>
</template>
