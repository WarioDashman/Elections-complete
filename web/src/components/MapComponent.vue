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
  <div class="page">

    <div class="header">
      <h1>Nederlandse Verkiezingskaart</h1>
      <p>Klik op een provincie om informatie te bekijken.</p>
    </div>

    <div class="container">
      <div ref="mapContainer" class="map"></div>

      <div v-if="selected" class="sidebar">
        <h2>{{ selected.statnaam }}</h2>

        <p><strong>Code:</strong> {{ selected.statcode }}</p>
        <p><strong>Type:</strong> {{ selected.rubriek }}</p>
        <p><strong>Jaar:</strong> {{ selected.jaarcode }}</p>
      </div>
    </div>

    <div class="info-box" v-if="selected">

      <h3 class="title">
        {{ selected.statnaam }}
      </h3>

      <div class="grid">

        <div class="card">
          <h4>Algemeen</h4>
          <p><strong>Code:</strong> {{ selected.statcode }}</p>
          <p><strong>Type:</strong> {{ selected.rubriek }}</p>
        </div>

        <div class="card">
          <h4>Jaar info</h4>
          <p><strong>Jaar:</strong> {{ selected.jaarcode }}</p>
          <p><strong>Start:</strong> {{ selected.startdatum }}</p>
        </div>

        <div class="card">
          <h4>Status</h4>
          <p><strong>Gebied:</strong> actief</p>
          <p><strong>ID:</strong> {{ selected.id }}</p>
        </div>

      </div>
    </div>

    <div v-else class="info-box">
      <h3>Klik op een provincie</h3>
    </div>
  </div>
</template>

<style scoped>
body {
  background: #e2e8f0;
}

.page {
  min-height: 100vh;
  background: #e2e8f0;
  padding: 24px;
  box-sizing: border-box;
}

.header {
  margin-bottom: 20px;
}

.header h1 {
  font-size: 42px;
  font-weight: 800;
  color: #111827;
  margin-bottom: 8px;
}

.header p {
  font-size: 18px;
  color: #475569;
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

.info-box {
  margin-top: 24px;
  background: white;
  padding: 24px;
  border-radius: 16px;
  box-shadow: 0 10px 30px rgba(0,0,0,0.08);
}

.info-box h3 {
  font-size: 22px;
  font-weight: 700;
  margin-bottom: 10px;
  color: #111827;
}

.info-box p,
.info-box li {
  font-size: 16px;
  color: #374151;
  line-height: 1.6;
}

.info-box ul {
  padding-left: 20px;
  margin-top: 10px;
}

.info-box {
  margin-top: 24px;
  background: white;
  padding: 24px;
  border-radius: 16px;
  box-shadow: 0 10px 30px rgba(0,0,0,0.08);
}

.title {
  font-size: 26px;
  font-weight: 700;
  margin-bottom: 16px;
  color: #111827;
}

.grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.card {
  background: #f8fafc;
  padding: 16px;
  border-radius: 12px;
  border: 1px solid #e5e7eb;
}

.card h4 {
  font-size: 16px;
  margin-bottom: 10px;
  color: #111827;
}

.card p {
  font-size: 14px;
  color: #374151;
  margin: 6px 0;
}
</style>
