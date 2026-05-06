<template>
  <div>
    <h1>Partijen - TK2023</h1>

    <div v-for="party in parties" :key="party.id">
      <strong>{{ party.name }}</strong>
    </div>

  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getAllParties } from '@/services/partyService'
import type { Party } from '../types';

const parties = ref<Party[]>([]);

onMounted(async () => {
    try {
        const data = await getAllParties('TK2023')
        parties.value = data
    } catch (err) {
        console.error('Failed to load parties:', err)
    }
})
</script>
