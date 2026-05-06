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
.container {
  display: flex;
}

.map {
  flex: 2;
  height: 600px;
}

.sidebar {
  flex: 1;
  min-width: 380px;
  padding: 32px;
  background: white;
  border-left: 1px solid #e5e7eb;
  box-shadow: -10px 0 30px rgba(0,0,0,0.05);
  color: #1f2937;
}

.sidebar h2 {
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 16px;
  color: #111827;
}
</style>
