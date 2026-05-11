<script setup lang="ts">
import { useRouter } from 'vue-router'
import LoadingComponent from '@/components/LoadingComponent.vue'
import type { Candidate } from '@/types'
import { formatNumber } from '@/utils/formatters'

const router = useRouter()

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
  return formatNumber(votes)
}
</script>

<template>
  <section class="px-6 pb-12">
    <!-- Section header -->
    <div class="flex items-center justify-between mb-6">
      <div>
        <h2 class="text-2xl font-bold text-[#111827]">Kandidatenlijst</h2>
        <p class="text-sm text-[#6b7280] mt-0.5">
          {{ candidates.length }} kandidaten · gesorteerd op resultaat 2023
        </p>
      </div>
      <LoadingComponent v-if="loading" size="sm" message="Kandidaten laden…" />
    </div>

    <div
      v-if="error"
      class="mb-6 px-4 py-3 border-l-4 border-amber-400 bg-orange-50 text-red-800 rounded-r"
    >
      {{ error }}
    </div>

    <!-- Table -->
    <div class="overflow-x-auto rounded-xl border border-[#e5e7eb] shadow-sm">
      <table class="w-full border-collapse text-sm">
        <thead>
          <tr class="bg-[#15365F] text-white text-left">
            <th class="px-4 py-3 font-semibold w-16">#</th>
            <th class="px-4 py-3 font-semibold">Kandidaat</th>
            <th class="px-4 py-3 font-semibold text-right">Stemmen 2023</th>
            <th class="px-4 py-3 font-semibold text-right">Stemmen 2021</th>
          </tr>
        </thead>

        <tbody>
          <tr
            v-for="(candidate, index) in candidates"
            :key="candidate.id"
            class="border-t border-[#e5e7eb] transition-colors hover:bg-[#f0f4ff] cursor-pointer"
            :class="index % 2 === 0 ? 'bg-white' : 'bg-[#f9fafb]'"
            @click="router.push(`/candidates/${candidate.electionId ?? 'TK2023'}/${candidate.id}`)"
          >
            <td class="px-4 py-3 text-[#6b7280] font-mono">{{ candidate.listPosition }}</td>
            <td class="px-4 py-3">
              <div class="flex items-center gap-3">
                <div>
                  <div class="font-semibold text-[#111827]">{{ fullName(candidate) }}</div>
                  <div class="flex items-center gap-2 mt-0.5">
                    <span v-if="candidate.elected" class="text-xs font-medium text-green-700 bg-green-100 px-1.5 py-0.5 rounded-full">
                      Gekozen
                    </span>
                    <span v-if="candidate.ranking" class="text-xs text-[#6b7280]">
                      Rang {{ candidate.ranking }}
                    </span>
                  </div>
                </div>
              </div>
            </td>
            <td class="px-4 py-3 text-right tabular-nums font-medium text-[#111827]">
              {{ formatVotes(candidate.result2023 ?? candidate.nationalVotes) }}
            </td>
            <td class="px-4 py-3 text-right tabular-nums text-[#6b7280]">
              {{ formatVotes(candidate.result2021) }}
            </td>
          </tr>

          <tr v-if="candidates.length === 0 && !loading">
            <td colspan="4" class="px-4 py-12 text-center text-[#6b7280]">
              Geen kandidaten gevonden voor deze partij.
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>
