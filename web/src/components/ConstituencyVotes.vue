<template>
  <div>
    <h1>{{ election?.name }} - Kieskring stemmen</h1>

    <div v-if="election">
      <pre>{{ election }}</pre>
    </div>

    <div v-else>Loading...</div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { getAllConstituencies } from "@/services/constituencyService";

const election = ref(null);

onMounted(async () => {
  try {
    const data = await getAllConstituencies();
    console.log("BACKEND DATA:", data);
    election.value = data;
  } catch (err) {
    console.error("Failed to load constituency data:", err);
  }
});
</script>
