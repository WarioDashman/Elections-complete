<script setup lang="ts">
import { ref } from 'vue'
import PageHeroComponent from '@/components/PageHeroComponent.vue'
import MapComponent from '@/components/interactivemap/MapComponent.vue'

const selectedYear = ref<number | string>(2023)
const YEARS = [2023, 2021]
</script>

<template>
  <PageHeroComponent
    title="Stemmenkaart"
    icon="fas fa-map-location-dot"
    description="Klik op een gemeente om stemgegevens per kieskring te bekijken."
    :years="YEARS"
    :selected-year="selectedYear"
    @select-year="selectedYear = $event"
  />
  <MapComponent :election-id="`TK${selectedYear}`" />
</template>
