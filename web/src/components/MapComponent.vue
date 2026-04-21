<script setup lang="ts">
import L from "leaflet";
import { onMounted, ref } from "vue";

const mapContainer = ref(null);
const selected = ref<null | any>(null);

onMounted(async () => {
  console.log("Map init start");

  const map = L.map(mapContainer.value!).setView([52.3, 5.5], 7);

  map.on("click", () => {
    console.log("MAP CLICK (achtergrond werkt)");
  });

  console.log("Map created");

  const url = "/gemeente.geojson";
  console.log("Fetching:", url);

  const res = await fetch(url);
  console.log("Fetch status:", res.status);

  const gemeenten = await res.json();

  console.log("GeoJSON loaded");
  console.log("Feature count:", gemeenten.features?.length);

  const layer = L.geoJSON(gemeenten, {
    interactive: true,

    style: (feature: any) => {
      return {
        color: "#333",
        weight: 1,
        fillColor: "#4f46e5",
        fillOpacity: 0.5
      };
    },

    onEachFeature: (feature: any, layer: any) => {
      layer.options.interactive = true;

      // 🖱️ CLICK
      layer.on("click", (e: any) => {
        console.log("CLICK EVENT");
        console.log("Feature:", feature.properties);

        selected.value = feature.properties;

        layer.setStyle({
          fillOpacity: 0.8
        });
      });

      layer.on("mouseover", () => {
        layer.setStyle({
          fillOpacity: 0.7
        });
      });

      layer.on("mouseout", () => {
        layer.setStyle({
          fillOpacity: 0.5
        });
      });
    }
  }).addTo(map);

  console.log("GeoJSON layer added");

  map.fitBounds(layer.getBounds());

  console.log("Map fitted to bounds");
});
</script>

<template>
  <div class="container">
    <div ref="mapContainer" class="map"></div>

    <div class="sidebar">
      <div v-if="selected?.statnaam">
        <h2>{{ selected.statnaam }}</h2>

        <p><strong>Code:</strong> {{ selected.statcode }}</p>
        <p><strong>Type:</strong> {{ selected.rubriek }}</p>
        <p><strong>Jaar:</strong> {{ selected.jaarcode }}</p>
      </div>

      <div v-else>
        <p>Klik op een gebied op de kaart</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.container {
  display: flex;
}

.map {
  flex: 2;
  height: 600px;
}

.sidebar {
  flex: 1;
  padding: 20px;
  background: #f8fafc;
  border-left: 1px solid #ddd;
  font-family: sans-serif;
}
</style>
