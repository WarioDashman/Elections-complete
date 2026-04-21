<script setup lang="ts">
import L from "leaflet";
import { onMounted, ref } from "vue";

const mapContainer = ref(null);
const selected = ref<null | any>(null);

onMounted(async () => {
  console.log("Map init start");

  const map = L.map(mapContainer.value!).setView([52.3, 5.5], 7);

  console.log("Map created");

  const url = "/gemeenten.geojson";
  console.log("Fetching:", url);

  const res = await fetch(url);

  console.log("Fetch status:", res.status);

  const gemeenten = await res.json();

  console.log("GeoJSON loaded:", gemeenten);
  console.log("Features count:", gemeenten.features?.length);

  const layer = L.geoJSON(gemeenten, {
    interactive: true,

    style: (feature) => {
      console.log(" styling feature:", feature?.properties?.statnaam);

      return {
        color: "#333",
        weight: 1,
        fillColor: "#4f46e5",
        fillOpacity: 0.5
      };
    },

    onEachFeature: (feature, layer) => {
      console.log("Feature added:", feature.properties);

      layer.options.interactive = true;

      layer.on("click", (e) => {
        console.log("CLICK EVENT FIRED");
        console.log("Feature clicked:", feature.properties);

        selected.value = feature.properties;
      });

      layer.on("mouseover", () => {
        console.log("Hover:", feature.properties.statnaam);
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
      <div v-if="selected && selected.statnaam">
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
