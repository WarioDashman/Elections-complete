<script setup lang="ts">
import L from "leaflet";
import { onMounted, ref } from "vue";

const mapContainer = ref(null);

onMounted(() => {
  const map = L.map(mapContainer.value!, {
    zoomControl: false,
    attributionControl: false
  });

  //Later opvullen met echte kieskringen!
  const districts = {
    type: "FeatureCollection",
    features: [
      {
        type: "Feature",
        properties: { name: "Kieskring A" },
        geometry: {
          type: "Polygon",
          coordinates: [[[4.5, 52.0], [5.0, 52.0], [5.0, 52.5], [4.5, 52.5], [4.5, 52.0]]]
        }
      },
      {
        type: "Feature",
        properties: { name: "Kieskring B" },
        geometry: {
          type: "Polygon",
          coordinates: [[[5.0, 52.0], [5.5, 52.0], [5.5, 52.5], [5.0, 52.5], [5.0, 52.0]]]
        }
      }
    ]
  };

  const layer = L.geoJSON(districts, {
    style: {
      color: "#222",
      weight: 1,
      fillColor: "#6366f1",
      fillOpacity: 0.6
    },
    onEachFeature: (feature, layer) => {
      layer.on("click", () => {
        alert(feature.properties.name);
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
  height: 500px;
  background: #f8fafc;
}
</style>
