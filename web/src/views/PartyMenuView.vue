<script setup lang="ts">
import { onMounted, ref, watch, computed } from 'vue'
import PageHeroComponent from '@/components/PageHeroComponent.vue'
import SearchInputComponent from '@/components/SearchInputComponent.vue'
import PartyCard from '@/components/parties/PartyCard.vue'
import AlertBannerComponent from '@/components/AlertBannerComponent.vue'
import LoadingComponent from '@/components/LoadingComponent.vue'
import { usePartyStore } from '@/stores/partyStore'
import { getFractieByAfkorting } from '@/services/fractieService'
import type { Party, Fractie } from '@/types'
import { ELECTION_YEARS_WITH_ALL, ELECTION_YEARS } from '@/utils/constants'

const partyStore = usePartyStore()

const selectedYear = ref<number | string>(2023)
const parties  = ref<Party[]>([])
const fracties = ref<Map<string, Fractie>>(new Map())
const loading  = ref(false)
const error    = ref<string | null>(null)
const query    = ref('')

function getLiveSeats(party: Party): number | null {
  const nameLower = party.name.toLowerCase()
  for (const [, f] of fracties.value) {
    if ((f.naamNL ?? '').toLowerCase().includes(nameLower) ||
        nameLower.includes((f.afkorting ?? '').toLowerCase())) {
      return f.aantalZetels
    }
  }
  return null
}

async function fetchParties() {
  loading.value = true
  error.value = null
  try {
    if (selectedYear.value === 'all') {
      await Promise.all(ELECTION_YEARS.map((y) => partyStore.fetchParties(`TK${y}`)))
      const seen = new Set<number>()
      parties.value = ELECTION_YEARS.flatMap((y) => partyStore.getParties(`TK${y}`)).filter((p) => {
        if (seen.has(p.id)) return false
        seen.add(p.id)
        return true
      })
    } else {
      await partyStore.fetchParties(`TK${selectedYear.value}`)
      parties.value = partyStore.getParties(`TK${selectedYear.value}`)
    }
  } catch {
    error.value = 'Kon partijen niet laden. Probeer het later opnieuw.'
  } finally {
    loading.value = false
  }
}

function selectYear(year: number | string) {
  selectedYear.value = year
}

onMounted(() => {
  fetchParties()
  getFractieByAfkorting().then((m) => { fracties.value = m }).catch(() => {})
})

watch(selectedYear, fetchParties)

const visibleParties = computed(() => {
  let items = [...parties.value]
  if (query.value.trim()) {
    const q = query.value.toLowerCase()
    items = items.filter((p) => p.name.toLowerCase().includes(q))
  }
  return items.sort((a, b) => a.name.localeCompare(b.name))
})
</script>

<template>
  <PageHeroComponent
    title="Politieke Partijen"
    icon="fas fa-flag"
    :description="selectedYear === 'all' ? 'Bekijk alle deelnemende partijen over alle Tweede Kamerverkiezingen.' : `Bekijk alle deelnemende partijen aan de Tweede Kamerverkiezingen van ${selectedYear}.`"
    :stat-value="loading ? '—' : parties.length"
    stat-label="Partijen"
    :selected-year="selectedYear"
    :years="ELECTION_YEARS_WITH_ALL"
    @select-year="selectYear"
  />

  <!-- Search bar -->
  <div class="sticky top-20 z-10 bg-[var(--surface-card)] border-b border-[var(--color-border)] shadow-sm px-6 py-3">
    <div class="max-w-6xl mx-auto">
      <div class="max-w-sm">
        <SearchInputComponent v-model="query" placeholder="Zoek een partij…" />
      </div>
    </div>
  </div>

  <!-- States -->
  <div v-if="loading" class="max-w-6xl mx-auto px-6">
    <LoadingComponent size="lg" message="Partijen laden…" />
  </div>
  <div v-else-if="error" class="max-w-6xl mx-auto px-6">
    <AlertBannerComponent variant="error" :message="error" />
  </div>

  <div v-else-if="visibleParties.length === 0" class="flex items-center justify-center py-24 text-[var(--color-text-muted)]">
    Geen partijen gevonden voor "{{ query }}".
  </div>

  <!-- Party grid -->
  <div v-else class="max-w-6xl mx-auto px-6 py-8">
    <p class="text-sm text-[var(--color-text-muted)] mb-5">{{ visibleParties.length }} partijen</p>
    <div class="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5 gap-4">
      <PartyCard
        v-for="party in visibleParties"
        :key="party.id"
        :party="party"
        :live-seats="getLiveSeats(party)"
      />
    </div>
  </div>
</template>
