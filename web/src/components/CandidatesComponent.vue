<template>
  <div>
    <h1>Kandidaten - TK2023 / VVD</h1>

    <div v-for="candidate in candidates" :key="candidate.id">
      <strong>{{ candidate.firstName }}, {{ candidate.lastName }}</strong>
    </div>

  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { getCandidatesByParty } from "@/services/candidateService";
import type { Candidate } from '../types';

const candidates = ref<Candidate[]>([]);

onMounted(async () => {
  try {
    const data = await getCandidatesByParty("TK2023", "VVD");
    console.log("BACKEND DATA:", data);
    candidates.value = data;
  } catch (err) {
    console.error("Failed to load candidates:", err);
  }
});
</script>
