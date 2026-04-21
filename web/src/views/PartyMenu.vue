<script setup lang="ts">
import { computed, ref } from 'vue'
import FooterComponent from '../components/Layout/FooterComponent.vue'
import NavBarComponent from '../components/Layout/NavBarComponent.vue'
import PageTitle from '@/components/Layout/PageTitle.vue'

type Party = {
  id: string
  name: string
  logoUrl: string
  cityTags?: string[] // optioneel
}

const selectedCity = ref<string>('all')
const sortBy = ref<'name'>('name')
const query = ref<string>('')
const onLogoError = (e: Event) => {
  ;(e.target as HTMLImageElement).src = '/favicon.ico'
}

const parties = ref<Party[]>([
  { id: 'd66', name: 'D66', logoUrl: 'web/public/D66.png' },
  { id: 'vvd', name: 'VVD', logoUrl: '/web/public/VVD.jpg' },
  { id: 'groenlinks', name: 'GroenLinks', logoUrl: '/web/public/GroenLinks.png' },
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
    <article v-for="party in visibleParties" :key="party.id" class="party-card">
      <img :src="party.logoUrl" :alt="party.name" @error="onLogoError" />
      <h3>{{ party.name }}</h3>
    </article>
  </section>
  <FooterComponent />
</template>

<style scoped></style>
