<script setup lang="ts">
import L from "leaflet";
import "leaflet/dist/leaflet.css";
import { onMounted, ref } from "vue";
import { Chart, registerables } from "chart.js";

Chart.register(...registerables);

const mapContainer = ref(null);
const selected = ref<any>(null);

let constituencies: any[] = [];

const normalize = (s: string) =>
    s?.toLowerCase().replace(/[^a-z]/g, "");

onMounted(async () => {
    const res2 = await fetch("http://localhost:8081/constituencies");
    constituencies = await res2.json();
    console.log("CONSTITUENCIES:", constituencies);

    const map = L.map(mapContainer.value!).setView([52.2, 5.3], 7);

    // L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
    //     attribution: "&copy; OpenStreetMap"
    // }).addTo(map);

    const res = await fetch("/gemeente.geojson");
    const gemeenten = await res.json();

    const geoLayer = L.geoJSON(gemeenten, {
        style: () => ({
            color: "red",
            weight: 1,
            fillColor: "yellow",
            fillOpacity: 0.5
        }),

        onEachFeature: (feature: any, layer: any) => {
            const geoName = feature.properties?.statnaam;

            const match = constituencies.find(
                (c: any) =>
                    normalize(c.name) === normalize(geoName)
            );

            layer.on("click", () => {
                console.log("GEO:", geoName);
                console.log("MATCH:", match);

                selected.value = match ?? {
                    name: geoName,
                    cast: null,
                    totalCounted: null,
                    invalidVotes: null,
                    blankVotes: null
                };
            });

            layer.on("mouseover", () => {
                layer.setStyle({ fillOpacity: 0.7 });
            });

            layer.on("mouseout", () => {
                layer.setStyle({ fillOpacity: 0.5 });
            });
        }
    }).addTo(map);

    console.log("BOUNDS:", geoLayer.getBounds());
    console.log("LAYERS:", geoLayer.getLayers().length);

    // zoom to Netherlands
    map.fitBounds(geoLayer.getBounds());
});
</script>

<template>
    <div class="page">

        <div class="header">
            <h1>Nederlandse Verkiezingskaart</h1>
            <p>Klik op een gemeente om informatie te bekijken.</p>
        </div>

        <div class="container">
            <div ref="mapContainer" class="map"></div>
        </div>

        <div v-if="selected" class="info-box">
            <h3 class="title">{{ selected.name }}</h3>

            <div class="grid">
                <div class="card">
                    <h4>Votes</h4>
                    <p><strong>Cast:</strong> {{ selected.cast }}</p>
                    <p><strong>Total counted:</strong> {{ selected.totalCounted }}</p>
                </div>

                <div class="card">
                    <h4>Invalid / Blank</h4>
                    <p><strong>Invalid:</strong> {{ selected.invalidVotes }}</p>
                    <p><strong>Blank:</strong> {{ selected.blankVotes }}</p>
                </div>

                <div class="card">
                    <h4>Status</h4>
                    <p><strong>Area:</strong> active</p>
                </div>
            </div>
        </div>

        <div v-else class="info-box">
            <h3>Klik op een gemeente</h3>
        </div>

    </div>
</template>

<style scoped>
.page {
    min-height: 100vh;
    background: #e2e8f0;
    padding: 24px;
}

.header h1 {
    font-size: 42px;
    font-weight: 800;
}

.container {
    height: 600px;
}

.map {
    height: 600px;
    width: 100%;
}

.info-box {
    margin-top: 20px;
    background: white;
    padding: 20px;
    border-radius: 12px;
}

.grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 16px;
}

.card {
    background: #f8fafc;
    padding: 16px;
    border-radius: 10px;
}
</style>
