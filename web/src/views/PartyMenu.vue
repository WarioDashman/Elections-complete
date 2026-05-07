<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'

import PageTitle from '@/components/Layout/PageTitle.vue'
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
</script>

<template>
  <PageTitle title="Alle partijen" subtitle="Kies een partij" />

  <div class="px-4 pt-3">
    <input
      v-model="query"
      class="w-full max-w-xs px-3 py-2 border border-[#c7cbd1] rounded-md text-[0.95rem] focus:outline-none focus:ring-2 focus:ring-blue-300"
      type="search"
      placeholder="Zoek een partij…"
    />
  </div>

  <p v-if="loading" class="px-4 py-4 text-[#6b7280]">Partijen laden…</p>
  <p v-else-if="error" class="px-4 py-4 text-red-800">{{ error }}</p>
  <p v-else-if="visibleParties.length === 0" class="px-4 py-4 text-[#6b7280]">
    Geen partijen gevonden.
  </p>

  <section
    v-else
    class="grid grid-cols-[repeat(auto-fill,minmax(180px,1fr))] gap-4 p-4"
  >
    <PartyCard
      v-for="party in visibleParties"
      :key="party.id"
      :party="party"
      :logo-url="party.logoUrl ?? '/favicon.ico'"
    />
  </section>
</template>
