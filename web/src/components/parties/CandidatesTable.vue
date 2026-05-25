<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import LoadingComponent from '@/components/LoadingComponent.vue'
import PaginationComponent from '@/components/PaginationComponent.vue'
import SearchInputComponent from '@/components/SearchInputComponent.vue'
import type { Candidate } from '@/types'
import { formatNumber, candidateDisplayName } from '@/utils/formatters'

const PAGE_SIZE = 5

const router = useRouter()

type CandidateWithHistory = Candidate & {
  result2023?: number
  result2021?: number
}

const props = defineProps<{
  candidates: CandidateWithHistory[]
  loading: boolean
  error: string | null
  searchQuery?: string
}>()

const emit = defineEmits<{
  'update:searchQuery': [value: string]
}>()

const page = ref(0)

const paginatedCandidates = computed(() =>
  props.candidates.slice(page.value * PAGE_SIZE, (page.value + 1) * PAGE_SIZE)
)

// Reset to first page whenever the list changes (e.g. party navigation)
watch(() => props.candidates, () => { page.value = 0 })

function fullName(candidate: CandidateWithHistory) {
  return candidateDisplayName(candidate, `Kandidaat ${candidate.listPosition}`)
}
</script>

<template>
  <section class="w-full pb-12">
    <!-- Section header -->
    <div class="flex items-center justify-between gap-4 mb-6">
      <div class="shrink-0">
        <h2 class="text-2xl font-bold text-[var(--color-heading)]">Kandidatenlijst</h2>
        <p class="text-sm text-[var(--color-text-muted)] mt-0.5">
          {{ candidates.length }} kandidaten · gesorteerd op resultaat 2023
        </p>
      </div>
      <div class="flex items-center gap-3">
        <LoadingComponent v-if="loading" size="sm" message="Kandidaten laden…" />
        <div class="w-48">
          <SearchInputComponent
            :model-value="searchQuery ?? ''"
            placeholder="Zoek kandidaat…"
            @update:model-value="emit('update:searchQuery', $event)"
          />
        </div>
      </div>
    </div>

    <div
      v-if="error"
      class="mb-6 px-4 py-3 border-l-4 border-amber-400 bg-[var(--color-error-bg)] text-[var(--color-error-text)] rounded-r"
    >
      {{ error }}
    </div>

    <!-- Table -->
    <div class="overflow-x-auto rounded-xl border border-[var(--color-border)] shadow-sm">
      <table class="w-full border-collapse text-sm">
        <thead>
          <tr class="bg-[var(--primary)] text-white text-left">
            <th class="px-4 py-3 font-semibold w-16">#</th>
            <th class="px-4 py-3 font-semibold">Kandidaat</th>
            <th class="px-4 py-3 font-semibold text-right">Stemmen 2023</th>
            <th class="px-4 py-3 font-semibold text-right">Stemmen 2021</th>
          </tr>
        </thead>

        <tbody>
          <template v-if="loading && candidates.length === 0">
            <tr v-for="i in 5" :key="`skel-${i}`" class="border-t border-[var(--color-border)] animate-pulse">
              <td class="px-4 py-3"><div class="h-4 w-8 bg-[var(--color-background-mute)] rounded" /></td>
              <td class="px-4 py-3"><div class="h-4 w-48 bg-[var(--color-background-mute)] rounded" /></td>
              <td class="px-4 py-3 text-right"><div class="h-4 w-20 bg-[var(--color-background-mute)] rounded ml-auto" /></td>
              <td class="px-4 py-3 text-right"><div class="h-4 w-20 bg-[var(--color-background-mute)] rounded ml-auto" /></td>
            </tr>
          </template>

          <tr
            v-for="(candidate, index) in paginatedCandidates"
            :key="candidate.id"
            class="border-t border-[var(--color-border)] transition-colors hover:bg-[var(--primary-tint)] cursor-pointer"
            :class="index % 2 === 0 ? 'bg-[var(--surface-card)]' : 'bg-[var(--surface)]'"
            @click="router.push(`/candidates/${candidate.electionId ?? 'TK2023'}/${candidate.id}`)"
          >
            <td class="px-4 py-3 text-[var(--color-text-muted)] font-mono">{{ candidate.listPosition }}</td>
            <td class="px-4 py-3">
              <div class="flex items-center gap-3">
                <div>
                  <div class="font-semibold text-[var(--color-heading)]">{{ fullName(candidate) }}</div>
                  <div class="flex items-center gap-2 mt-0.5">
                    <span v-if="candidate.elected" class="text-xs font-medium text-[var(--badge-elected-text)] bg-[var(--badge-elected-bg)] px-1.5 py-0.5 rounded-full">
                      Gekozen
                    </span>
                    <span v-if="candidate.ranking" class="text-xs text-[var(--color-text-muted)]">
                      Rang {{ candidate.ranking }}
                    </span>
                  </div>
                </div>
              </div>
            </td>
            <td class="px-4 py-3 text-right tabular-nums font-medium text-[var(--color-heading)]">
              {{ formatNumber(candidate.result2023 ?? candidate.nationalVotes) }}
            </td>
            <td class="px-4 py-3 text-right tabular-nums text-[var(--color-text-muted)]">
              {{ formatNumber(candidate.result2021) }}
            </td>
          </tr>

          <tr v-if="candidates.length === 0 && !loading">
            <td colspan="4" class="px-4 py-12 text-center text-[var(--color-text-muted)]">
              Geen kandidaten gevonden voor deze partij.
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <PaginationComponent
      :page="page"
      :total="candidates.length"
      :page-size="PAGE_SIZE"
      @update:page="page = $event"
    />
  </section>
</template>
