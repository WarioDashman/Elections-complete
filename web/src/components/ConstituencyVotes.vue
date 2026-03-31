<template>
  <div>
    <h1>Stemmen per kieskring: {{ election.name }}</h1>

    <div v-for="constituencyId in constituencyIds" :key="constituencyId" class="mb-6">
      <h2>{{ constituencyId }}</h2>
      <table border="1" cellpadding="4">
        <thead>
        <tr>
          <th>Partij</th>
          <th>Stemmen</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="party in election.parties" :key="party.name">
          <td>{{ party.name }}</td>
          <td>{{ party.votesPerConstituency[constituencyId] || 0 }}</td>
        </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import axios from 'axios';

const election = ref({ name: '', parties: [] });

const constituencyIds = computed(() => {
  const ids = new Set();
  election.value.parties.forEach(party => {
    if (party.votesPerConstituency) {
      Object.keys(party.votesPerConstituency).forEach(id => ids.add(id));
    }
  });
  return Array.from(ids);
});

onMounted(async () => {
  try {
    const response = await axios.get('/votes/TK2023');
    election.value = response.data;
  } catch (error) {
    console.error('Fout bij ophalen stemmen:', error);
  }
});
</script>

<style scoped>
table {
  border-collapse: collapse;
  width: 100%;
}

th, td {
  padding: 6px 10px;
  text-align: left;
}
</style>
