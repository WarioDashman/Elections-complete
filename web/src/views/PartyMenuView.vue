<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'

import PartyCard from '@/components/parties/PartyCard.vue'
import { getAllParties } from '@/services/partyService'
import type { Party } from '@/types'

const YEARS = [2023, 2021]

const selectedYear = ref(2023)
const yearOpen = ref(false)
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

function selectYear(year: number) {
  selectedYear.value = year
  yearOpen.value = false
}

function closeDropdown() {
  yearOpen.value = false
}

onMounted(() => {
  fetchParties()
  window.addEventListener('click', closeDropdown)
})

onUnmounted(() => {
  window.removeEventListener('click', closeDropdown)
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
  <!-- Page header -->
  <div class="bg-[#15365F] text-white px-6 py-14">
    <div class="max-w-6xl mx-auto flex items-center justify-between gap-6">
      <div>
        <p class="text-blue-300 text-xs font-semibold uppercase tracking-widest mb-3">Tweede Kamer</p>
        <h1 class="text-4xl font-bold leading-tight">Politieke Partijen</h1>
        <p class="text-blue-200 text-sm mt-3 max-w-lg leading-relaxed">
          Bekijk alle deelnemende partijen aan de Tweede Kamerverkiezingen van {{ selectedYear }}.
        </p>
      </div>

      <div class="flex items-center gap-6 shrink-0">
        <div class="text-center">
          <p class="text-3xl font-bold">{{ loading ? '—' : parties.length }}</p>
          <p class="text-blue-300 text-xs mt-0.5 uppercase tracking-wider">Partijen</p>
        </div>
        <div class="w-px h-10 bg-blue-700"></div>

        <!-- Year dropdown -->
        <div class="text-center relative">
          <button
            class="flex items-center justify-center gap-1 cursor-pointer bg-transparent border-none p-0 group"
            @click.stop="yearOpen = !yearOpen"
          >
            <p class="text-3xl font-bold">{{ selectedYear }}</p>
            <svg
              class="w-3 h-3 text-blue-400 mt-1.5 transition-transform duration-200"
              :class="yearOpen ? 'rotate-180' : ''"
              viewBox="0 0 10 6" fill="currentColor"
            >
              <path d="M0 0l5 6 5-6z" />
            </svg>
          </button>
          <p class="text-blue-300 text-xs mt-0.5 uppercase tracking-wider">Seizoen</p>

          <div
            v-if="yearOpen"
            class="absolute top-full left-1/2 -translate-x-1/2 mt-2 bg-[#0d2240] rounded-lg shadow-xl py-1 min-w-[72px] z-20"
            @click.stop
          >
            <button
              v-for="year in YEARS"
              :key="year"
              class="block w-full text-center px-4 py-2 text-sm text-white hover:bg-white/10 cursor-pointer transition-colors"
              :class="year === selectedYear ? 'font-bold text-[#C3A456]' : 'font-normal'"
              @click="selectYear(year)"
            >
              {{ year }}
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>

  <!-- Search bar -->
  <div class="sticky top-18 z-10 bg-white border-b border-[#e5e7eb] px-6 py-3">
    <div class="max-w-6xl mx-auto">
      <input
        v-model="query"
        class="w-full max-w-sm px-4 py-2 border border-[#d1d5db] rounded-lg text-sm
               focus:outline-none focus:ring-2 focus:ring-[#15365F]/30 focus:border-[#15365F]"
        type="search"
        placeholder="Zoek een partij…"
      />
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
