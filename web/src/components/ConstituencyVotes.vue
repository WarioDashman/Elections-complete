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

const election = ref(null);

onMounted(async () => {
  try {
    const response = await fetch(
      "http://localhost:8081/elections/TK2023?folderName=TK2023-Partial",
      {
        method: "POST"
      }
    );

    const data = await response.json();
    console.log("BACKEND DATA:", data);
    election.value = data;

  } catch (err) {
    console.error("Failed to load election results:", err);
  }
});
</script>
