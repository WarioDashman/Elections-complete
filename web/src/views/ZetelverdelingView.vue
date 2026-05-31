<script setup lang="ts">
import { ref, computed } from 'vue'
import PageHeroComponent from '@/components/PageHeroComponent.vue'
import ZetelVerdelingComponent from '@/components/landing/ZetelVerdelingComponent.vue'

const selectedYear = ref<number | string>(2023)
const YEARS = [2023, 2021]

const PARTY_COUNTS: Record<number, number> = { 2023: 15, 2021: 17 }
const partyCount = computed(() => PARTY_COUNTS[Number(selectedYear.value)] ?? 15)
</script>

<template>
  <PageHeroComponent
    title="Zetelverdeling"
    icon="fas fa-landmark"
    description="Bekijk hoe de 150 zetels in de Tweede Kamer verdeeld zijn na de verkiezingen."
    :stat-value="partyCount"
    stat-label="Partijen"
    :years="YEARS"
    :selected-year="selectedYear"
    @select-year="selectedYear = $event"
  />
  <ZetelVerdelingComponent :year="selectedYear" />
</template>
