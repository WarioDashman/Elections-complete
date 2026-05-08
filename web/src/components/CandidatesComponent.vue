<template>
<option v-for="c in candidates" :key="c.id" :value="c.id"> {{ c.firstName }}. {{ c.lastName }}</option>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { getCandidatesByParty } from "@/services/candidateService";
import type { Candidate } from '../types';

const candidates = ref<Candidate[]>([]);

onMounted(async () => {
  try {
    const data = await getCandidatesByParty("TK2023", "VVD");
    candidates.value = data;
  } catch (err) {
    console.error("Failed to load candidates:", err);
  }
});
</script>
