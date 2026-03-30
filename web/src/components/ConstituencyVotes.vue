<template>
  <div>
    <h1>{{ election?.name }} - Kieskring stemmen</h1>
    <div v-if="election">
      <div v-for="(votes, constituency) in election.constituencyVotes" :key="constituency">
        <h3>{{ constituency }}</h3>
        <p>{{ votesAsString(votes) }}</p>
      </div>
    </div>
    <p v-else>Loading...</p>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";

const election = ref(null);

onMounted(async () => {
  try {
    const response = await fetch("http://localhost:8081/elections/TK2023", {
      method: "POST"
    });
    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`);
    }
    const data = await response.json();
    election.value = data;
  } catch (err) {
    console.error("Failed to load election results:", err);
  }
});

function votesAsString(votes) {
  return Object.entries(votes)
    .map(([party, count]) => `${party}: ${count}`)
    .join(", ");
}
</script>

<style scoped>
h3 {
  margin-top: 1rem;
}
p {
  font-family: monospace;
}
</style>
