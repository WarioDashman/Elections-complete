<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'

import PartyCard from '@/components/Election/PartyCard.vue'
import { getAllParties } from '@/services/partyService'
import type { Party } from '@/types'

const ELECTION_ID = 'TK2023'

const parties = ref<Party[]>([])
const loading = ref(false)
const error = ref<string | null>(null)
const query = ref('')

onMounted(async () => {
  loading.value = true
  try {
    parties.value = await getAllParties(ELECTION_ID)
  } catch {
    error.value = 'Kon partijen niet laden. Probeer het later opnieuw.'
  } finally {
    loading.value = false
  }
})

const visibleParties = computed(() => {
  let items = [...parties.value]
  if (query.value.trim()) {
    const q = query.value.toLowerCase()
    items = items.filter((p) => p.name.toLowerCase().includes(q))
  }
  return items.sort((a, b) => a.name.localeCompare(b.name))
})

const electedCount = computed(() => parties.value.filter((p) => p.elected).length)
</script>

<template>
  <!-- Page header -->
  <div class="bg-[#15365F] text-white px-6 py-10">
    <div class="max-w-6xl mx-auto">
      <h1 class="text-4xl font-bold mb-1 max-md:text-3xl">Alle partijen</h1>
      <p class="text-white/70 text-lg">
        Tweede Kamerverkiezingen 2023 ·
        <span v-if="!loading">{{ electedCount }} partijen gekozen</span>
      </p>
    </div>
  </div>

  <!-- Search bar -->
  <div class="sticky top-0 z-10 bg-white border-b border-[#e5e7eb] px-6 py-3">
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

  <div v-else-if="error" class="max-w-6xl mx-auto px-6 mt-8 px-4 py-3 border-l-4 border-amber-400 bg-orange-50 text-red-800">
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
