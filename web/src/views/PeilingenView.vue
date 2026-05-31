<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import PageHeroComponent from '@/components/PageHeroComponent.vue'
import { getPeilingen } from '@/services/peilingenService'
import type { PeilingenData, ElectionPolls } from '@/services/peilingenService'

const data = ref<PeilingenData | null>(null)
const loading = ref(true)
const error = ref(false)
const selectedYear = ref('2023')
const selectedPollIndex = ref(0)

onMounted(async () => {
    try {
        data.value = await getPeilingen()
    } catch {
        error.value = true
    } finally {
        loading.value = false
    }
})

// Map display year ("2023") to election id ("TK2023")
const selectedElection = computed<ElectionPolls | null>(() =>
    data.value?.elections.find((e) => e.id === `TK${selectedYear.value}`) ?? null
)

const availableYears = computed(() =>
    data.value?.elections.map((e) => e.id.replace('TK', '')) ?? []
)

const selectedPoll = computed(() =>
    selectedElection.value?.polls[selectedPollIndex.value] ?? null
)

function selectYear(year: number | string) {
    selectedYear.value = String(year)
    selectedPollIndex.value = 0
}

const chartRows = computed(() => {
    if (!selectedPoll.value || !selectedElection.value) return []
    const resultsMap = Object.fromEntries(
        selectedElection.value.results.map((p) => [p.name, p.seats])
    )
    // All parties from either poll or results
    const allNames = new Set([
        ...selectedPoll.value.parties.map((p) => p.name),
        ...selectedElection.value.results.map((p) => p.name),
    ])
    return [...allNames]
        .map((name) => {
            const poll = selectedPoll.value!.parties.find((p) => p.name === name)?.seats ?? 0
            const result = resultsMap[name] ?? 0
            return { name, poll, result, diff: poll - result }
        })
        .filter((r) => r.poll > 0 || r.result > 0)
        .sort((a, b) => b.poll - a.poll)
})

const maxSeats = computed(() =>
    Math.max(...chartRows.value.flatMap((r) => [r.poll, r.result]), 1)
)

function barWidth(seats: number) {
    return `${(seats / maxSeats.value) * 100}%`
}

function diffClass(diff: number) {
    if (diff > 0) return 'text-[var(--color-success-text)]'
    if (diff < 0) return 'text-red-500'
    return 'text-[var(--color-text-muted)]'
}

function diffLabel(diff: number) {
    if (diff > 0) return `+${diff}`
    if (diff < 0) return `${diff}`
    return '±0'
}

function formatDate(iso: string) {
    return new Date(iso).toLocaleDateString('nl-NL', { day: 'numeric', month: 'long', year: 'numeric' })
}
</script>

<template>
  <PageHeroComponent
    title="Peilingen"
    icon="fas fa-chart-bar"
    subtitle="Verkiezingen"
    description="Zetelpeilingen vergeleken met de officiële verkiezingsuitslag"
    :years="availableYears"
    :selected-year="selectedYear"
    @select-year="selectYear"
  />

  <div class="w-full max-w-5xl mx-auto px-6 py-10 flex flex-col gap-10">

    <div v-if="loading" class="flex items-center justify-center py-20 text-[var(--color-text-muted)] gap-3">
      <i class="fas fa-spinner fa-spin" />
      <span class="text-sm">Peilingen laden…</span>
    </div>

    <div v-else-if="error" class="bg-[var(--color-error-bg)] border border-[var(--danger-border)] rounded-xl p-6 text-[var(--color-error-text)] text-sm text-center">
      <i class="fas fa-circle-exclamation mr-2" />
      Kon de peiling-data niet laden. Probeer de pagina te vernieuwen.
    </div>

    <template v-else-if="data">

      <template v-if="selectedElection">

        <!-- Poll selector -->
        <section class="flex flex-col gap-3">
          <h2 class="text-xl font-bold text-[var(--primary-text)] m-0">Peiling</h2>
          <div class="flex flex-wrap gap-2">
            <button
              v-for="(poll, i) in selectedElection.polls"
              :key="i"
              @click="selectedPollIndex = i"
              class="px-4 py-2 rounded-lg text-sm font-medium transition-colors border"
              :class="selectedPollIndex === i
                ? 'bg-[var(--accent)] text-[var(--primary)] border-[var(--accent)]'
                : 'bg-[var(--surface-card)] text-[var(--color-text)] border-[var(--color-border)] hover:border-[var(--accent)] hover:text-[var(--primary-text)]'"
            >
              {{ poll.firm }}
              <span class="ml-1.5 text-xs opacity-70">{{ formatDate(poll.date) }}</span>
            </button>
          </div>
        </section>

        <!-- Chart -->
        <section v-if="selectedPoll" class="flex flex-col gap-4">
          <div class="flex items-center justify-between flex-wrap gap-2">
            <h2 class="text-xl font-bold text-[var(--primary-text)] m-0">
              {{ selectedPoll.firm }} — {{ formatDate(selectedPoll.date) }}
            </h2>
            <div class="flex items-center gap-4 text-xs text-[var(--color-text-muted)]">
              <span class="flex items-center gap-1.5">
                <span class="inline-block w-3 h-3 rounded-sm bg-[var(--primary)]" /> Peiling
              </span>
              <span class="flex items-center gap-1.5">
                <span class="inline-block w-3 h-3 rounded-sm bg-[var(--accent)]" /> Uitslag {{ selectedYear }}
              </span>
            </div>
          </div>

          <div class="bg-[var(--surface-card)] rounded-2xl border border-[var(--color-border)] shadow-sm overflow-hidden">
            <div class="flex flex-col divide-y divide-[var(--color-border)]">
              <div
                v-for="row in chartRows"
                :key="row.name"
                class="grid grid-cols-[110px_1fr_48px] items-center gap-3 px-4 py-2.5 hover:bg-[var(--surface)]/60 transition-colors"
              >
                <span class="text-xs font-semibold text-[var(--color-text)] truncate text-right pr-1">{{ row.name }}</span>

                <div class="flex flex-col gap-1">
                  <div class="flex items-center gap-2">
                    <div class="flex-1 bg-[var(--color-background-soft)] rounded-full h-3 overflow-hidden">
                      <div
                        class="h-3 rounded-full bg-[var(--primary)] transition-all duration-500"
                        :style="{ width: barWidth(row.poll) }"
                      />
                    </div>
                    <span class="text-xs font-bold text-[var(--primary-text)] w-5 text-right tabular-nums">{{ row.poll }}</span>
                  </div>
                  <div class="flex items-center gap-2">
                    <div class="flex-1 bg-[var(--color-background-soft)] rounded-full h-2 overflow-hidden">
                      <div
                        class="h-2 rounded-full bg-[var(--accent)]/60 transition-all duration-500"
                        :style="{ width: barWidth(row.result) }"
                      />
                    </div>
                    <span class="text-xs text-[var(--accent)] w-5 text-right tabular-nums">{{ row.result }}</span>
                  </div>
                </div>

                <span class="text-xs font-bold tabular-nums text-right" :class="diffClass(row.diff)">
                  {{ diffLabel(row.diff) }}
                </span>
              </div>
            </div>
          </div>

          <p class="text-xs text-[var(--color-text-muted)] text-right">
            Zetels zijn peilingsschattingen (totaal 150) · Uitslag: officiële {{ selectedYear }}-resultaten
          </p>
        </section>

        <!-- All polls comparison table -->
        <section class="flex flex-col gap-4">
          <h2 class="text-xl font-bold text-[var(--primary-text)] m-0">Alle peilingen — {{ selectedYear }}</h2>
          <div class="overflow-x-auto rounded-2xl border border-[var(--color-border)] shadow-sm">
            <table class="w-full text-sm border-collapse">
              <thead>
                <tr class="bg-[var(--primary)] text-white text-xs">
                  <th class="text-left px-4 py-3 font-semibold">Partij</th>
                  <th
                    v-for="poll in selectedElection.polls"
                    :key="poll.firm + poll.date"
                    class="text-center px-3 py-3 font-semibold whitespace-nowrap"
                  >
                    {{ poll.firm }}<br />
                    <span class="font-normal opacity-70 text-[10px]">{{ formatDate(poll.date) }}</span>
                  </th>
                  <th class="text-center px-3 py-3 font-semibold bg-[var(--accent)] text-[var(--primary)] whitespace-nowrap">
                    Uitslag {{ selectedYear }}
                  </th>
                </tr>
              </thead>
              <tbody>
                <tr
                  v-for="row in chartRows"
                  :key="row.name"
                  class="border-t border-[var(--color-border)] hover:bg-[var(--primary-tint)] transition-colors"
                >
                  <td class="px-4 py-2 font-medium text-[var(--color-heading)]">{{ row.name }}</td>
                  <td
                    v-for="poll in selectedElection.polls"
                    :key="poll.firm"
                    class="text-center px-3 py-2 tabular-nums text-[var(--color-text)]"
                  >
                    {{ poll.parties.find(p => p.name === row.name)?.seats ?? '—' }}
                  </td>
                  <td class="text-center px-3 py-2 tabular-nums font-semibold text-[var(--accent)]">
                    {{ row.result || '—' }}
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
          <p class="text-xs text-[var(--color-text-muted)]">
            Zetels zijn peilingsschattingen — geen officiële uitslag. Bron: I&O Research, Ipsos, Kantar.
          </p>
        </section>

      </template>
    </template>
  </div>
</template>
