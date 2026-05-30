<script setup lang="ts">
import { ref } from 'vue'
import PageHeroComponent from '@/components/PageHeroComponent.vue'
import ZetelVerdelingComponent from '@/components/landing/ZetelVerdelingComponent.vue'

const selectedYear = ref<number | string>(2023)
const YEARS = [2023, 2021]
</script>

<template>
  <PageHeroComponent
    title="Zetelverdeling"
    icon="fas fa-landmark"
    description="Bekijk hoe de 150 zetels in de Tweede Kamer verdeeld zijn na de verkiezingen."
    :years="YEARS"
    :selected-year="selectedYear"
    @select-year="selectedYear = $event"
  />
  <ZetelVerdelingComponent :year="selectedYear" />
</template>
