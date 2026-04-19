<script setup lang="ts">
import L from "leaflet";
import { onMounted } from "vue";

onMounted(async () => {
  const map = L.map("map").setView([52.3, 5.5], 7);

  L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png").addTo(map);

  const res = await fetch("http://localhost:8080/api/districts");
  const geojson = await res.json();

  L.geoJSON(geojson, {
    onEachFeature: (feature, layer) => {
      layer.on("click", () => {
        alert(`Geklikt op: ${feature.properties.name}`);
      });
    }
  }).addTo(map);
});
</script>

<template>

</template>

<style scoped>

</style>
