<script setup lang="ts">
import L from "leaflet";
import { onMounted, ref } from "vue";

const mapContainer = ref(null);

onMounted(async () => {
  const map = L.map(mapContainer.value!).setView([52.3, 5.5], 7);

  L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png")
    .addTo(map);

  const res = await fetch("http://localhost:8080/api/src/main/resources/TK2023-Partial/Constituency/Telling_TK2023_kieskring_Haarlem-Partial.eml.xml");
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
  <div ref="mapContainer" class="map"></div>
</template>

<style scoped>
.map {
  height: 500px;
}
</style>
