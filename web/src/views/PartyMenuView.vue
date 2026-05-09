<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import PageHeroComponent from '@/components/PageHeroComponent.vue'
import SearchInputComponent from '@/components/SearchInputComponent.vue'
import PartyCard from '@/components/parties/PartyCard.vue'
import { getAllParties } from '@/services/partyService'
import type { Party } from '@/types'

const YEARS = [2023, 2021]

const selectedYear = ref(2023)
const parties = ref<Party[]>([])
const loading = ref(false)
const error = ref<string | null>(null)
const query = ref('')

const electionId = computed(() => `TK${selectedYear.value}`)

async function fetchParties() {
  loading.value = true
  error.value = null
  try {
    parties.value = await getAllParties(electionId.value)
  } catch {
    error.value = 'Kon partijen niet laden. Probeer het later opnieuw.'
  } finally {
    loading.value = false
  }
}

function selectYear(year: number | string) {
  selectedYear.value = Number(year)
}

onMounted(() => {
  fetchParties()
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
    :description="`Bekijk alle deelnemende partijen aan de Tweede Kamerverkiezingen van ${selectedYear}.`"
    :stat-value="loading ? '—' : parties.length"
    stat-label="Partijen"
    :selected-year="selectedYear"
    :years="YEARS"
    @select-year="selectYear"
  />

  <!-- Search bar -->
  <div class="sticky top-18 z-10 bg-white border-b border-gray-100 shadow-sm px-6 py-3">
    <div class="max-w-6xl mx-auto">
      <div class="max-w-sm">
        <SearchInputComponent v-model="query" placeholder="Zoek een partij…" />
      </div>
    </div>
  </div>

  <!-- States -->
  <div v-if="loading" class="flex items-center justify-center py-24 text-[#6b7280]">
    <span class="text-lg">Partijen laden…</span>
  </div>

  <div v-else-if="error" class="max-w-6xl mx-auto px-6 mt-8 py-3 border-l-4 border-amber-400 bg-orange-50 text-red-800">
    {{ error }}
  </div>

  <div v-else-if="visibleParties.length === 0" class="flex items-center justify-center py-24 text-[#6b7280]">
    Geen partijen gevonden voor "{{ query }}".
  </div>

  <!-- Party grid -->
  <div v-else class="max-w-6xl mx-auto px-6 py-8">
    <p class="text-sm text-[#6b7280] mb-5">{{ visibleParties.length }} partijen</p>
    <div class="grid grid-cols-[repeat(auto-fill,minmax(180px,1fr))] gap-4">
      <PartyCard
        v-for="party in visibleParties"
        :key="party.id"
        :party="party"
      />
    </div>
  </div>
</template>
