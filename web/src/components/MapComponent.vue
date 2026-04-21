<script setup lang="ts">
import L from "leaflet";
import { onMounted, ref } from "vue";

const mapContainer = ref(null);

onMounted(async () => {
  const map = L.map(mapContainer.value!).setView([52.3, 5.5], 7);

  const res = await fetch("/src/assets/geoJSON/gemeenten.geojson");
  const gemeenten = await res.json();

  const layer = L.geoJSON(gemeenten, {
    style: {
      color: "#333",
      weight: 1,
      fillColor: "#4f46e5",
      fillOpacity: 0.5
    },

    onEachFeature: (feature, layer) => {
      layer.on("click", () => {
        alert(feature.properties.statnaam);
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
