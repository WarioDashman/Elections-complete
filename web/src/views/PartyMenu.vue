<script setup lang="ts">
import { computed, ref } from 'vue'

import PageTitle from '@/components/Layout/PageTitle.vue'
import PartyCard from '@/components/Election/PartyCard.vue'

type Party = {
  id: string
  name: string
  logoUrl: string
  cityTags?: string[] // optioneel
}

const selectedCity = ref<string>('all')
const sortBy = ref<'name'>('name')
const query = ref<string>('')

const parties = ref<Party[]>([
  { id: '50plus', name: '50PLUS', logoUrl: '/50PLUS.png' },
  { id: 'bbb', name: 'BBB', logoUrl: '/BBB.png' },
  { id: 'bij1', name: 'BIJ1', logoUrl: '/BIJ1.png' },
  { id: 'bvnl', name: 'BVNL', logoUrl: '/BVNL.png' },
  { id: 'cda', name: 'CDA', logoUrl: '/CDA.png' },
  { id: 'christenunie', name: 'ChristenUnie', logoUrl: '/ChristenUnie.png' },
  { id: 'd66', name: 'D66', logoUrl: '/D66.png' },
  { id: 'denk', name: 'DENK', logoUrl: '/DENK.png' },
  { id: 'fvd', name: 'Forum voor Democratie', logoUrl: '/FvD.png' },
  { id: 'groenlinks', name: 'GroenLinks', logoUrl: '/Groenlinks.png' },
  { id: 'ja21', name: 'JA21', logoUrl: '/JA21.png' },
  { id: 'lp', name: 'Libertaire Partij', logoUrl: '/LP.png' },
  { id: 'nsc', name: 'Nieuw Sociaal Contract', logoUrl: '/NSC.jpg' },
  { id: 'piratenpartij', name: 'Piratpartij', logoUrl: '/PiratenPartij.png' },
  { id: 'pvda', name: 'PvdA', logoUrl: '/PVDA.png' },
  { id: 'pvdd', name: 'PvdD', logoUrl: '/PvDD.png' },
  { id: 'pvv', name: 'PVV', logoUrl: '/PVV.png' },
  { id: 'sgp', name: 'SGP', logoUrl: '/SGP.png' },
  { id: 'sp', name: 'SP', logoUrl: '/SP.webp' },
  { id: 'volt', name: 'Volt', logoUrl: '/Volt.png' },
  { id: 'vvd', name: 'VVD', logoUrl: '/VVD.jpg' },
])

const visibleParties = computed(() => {
  let items = [...parties.value]

  // search
  if (query.value.trim()) {
    const q = query.value.toLowerCase()
    items = items.filter((p) => p.name.toLowerCase().includes(q))
  }

  // city filter (placeholder)
  if (selectedCity.value !== 'all') {
    items = items.filter((p) => p.cityTags?.includes(selectedCity.value))
  }

  // sort
  if (sortBy.value === 'name') {
    items.sort((a, b) => a.name.localeCompare(b.name))
  }

  return items
})
</script>

<template>
  <PageTitle title="Alle partijen" subtitle="kies een Partij" />
  <section class="party-grid">
    <PartyCard v-for="party in visibleParties" :key="party.id" :party="party" />
  </section>

</template>

<style scoped>
.party-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
  padding: 16px;
}
</style>
