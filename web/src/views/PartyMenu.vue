<script setup lang="ts">
import { computed, ref } from 'vue'
import FooterComponent from '../components/Layout/FooterComponent.vue'
import NavBarComponent from '../components/Layout/NavBarComponent.vue'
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
  { id: 'd66', name: 'D66', logoUrl: '/D66.png' },
  { id: 'vvd', name: 'VVD', logoUrl: '/VVD.jpg' },
  { id: 'groenlinks', name: 'GroenLinks', logoUrl: '/Groenlinks.png' },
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
  <NavBarComponent />
  <PageTitle title="Alle partijen" subTitle="kies een Partij" />
  <section class="party-grid">
    <PartyCard v-for="party in visibleParties" :key="party.id" :party="party" />
  </section>
  <FooterComponent />
</template>

<style scoped>
.party-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
  padding: 16px;
}
</style>
