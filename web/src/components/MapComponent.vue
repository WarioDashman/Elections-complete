<script setup lang="ts">
import L from "leaflet";
import { onMounted, ref } from "vue";
import gemeenten from "../assets/geoJSON/gemeenten.geojson";

const mapContainer = ref(null);

onMounted(() => {
  const map = L.map(mapContainer.value!).setView([52.3, 5.5], 7);

  const layer = L.geoJSON(gemeenten, {
    style: {
      color: "#333",
      weight: 1,
      fillColor: "#4f46e5",
      fillOpacity: 0.5
    },

    onEachFeature: (feature, layer) => {
      layer.on("click", () => {
        console.log(feature.properties);
        alert(feature.properties.statnaam || feature.properties.naam);
      });
    }
  }).addTo(map);

  map.fitBounds(layer.getBounds());
});
</script>

<template>
  <div ref="mapContainer" class="map"></div>
</template>

<style scoped>
.map {
  height: 600px;
  width: 100%;
}
</style>
