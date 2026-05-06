<script setup lang="ts">
import L from "leaflet";
import { onMounted, ref } from "vue";

const mapContainer = ref(null);
const selected = ref<null | any>(null);

onMounted(async () => {
  const map = L.map(mapContainer.value!).setView([52.3, 5.5], 7);

  map.getPane("overlayPane")!.style.pointerEvents = "auto";

  const url = "/provincie.geojson";
  const res = await fetch(url);
  const gemeenten = await res.json();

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

      layer.on("click", (e: any) => {
        selected.value = feature.properties;

        L.DomEvent.stopPropagation(e);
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
  } as any).addTo(map);

  setTimeout(() => {
    document.querySelectorAll("path").forEach((el: any) => {
      el.style.pointerEvents = "auto";
    });
  }, 300);

  map.fitBounds(layer.getBounds());
});
</script>

<template>
  <div class="container">
    <div ref="mapContainer" class="map"></div>

    <div v-if="selected" class="sidebar">
      <h2>{{ selected.statnaam }}</h2>

      <p><strong>Code:</strong> {{ selected.statcode }}</p>
      <p><strong>Type:</strong> {{ selected.rubriek }}</p>
      <p><strong>Jaar:</strong> {{ selected.jaarcode }}</p>
    </div>

      <div v-else>
        <p>Klik op een gebied op de kaart</p>
      </div>
    </div>
</template>

<style scoped>
body {
  background: #e2e8f0;
}

.container {
  height: 100vh;
  width: 100%;
  display: flex;
  overflow: hidden;
  background: #e2e8f0;
}

.leaflet-container {
  height: 100%;
  width: 100%;
  background: #cbd5f1;
}

.map {
  flex: 2;
  height: 600px;
  width: 100%;
  position: relative;
}

.sidebar {
  position: absolute;
  top: 20px;
  right: 20px;

  width: 360px;
  max-height: 80vh;

  padding: 28px;
  background: white;
  border-radius: 16px;

  box-shadow: 0 20px 60px rgba(0,0,0,0.15);

  color: #1f2937;
  z-index: 1000;

  overflow-y: auto;
}

.sidebar h2 {
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 16px;
  color: #111827;
}
</style>
