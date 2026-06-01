<script setup lang="ts">
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'

import { onMounted, ref, watch } from 'vue'
import type { FeatureCollection } from 'geojson'

const props = defineProps<{ electionId: string }>()

const mapContainer = ref<HTMLElement | null>(null)
const loading = ref(true)
const error = ref(false)

const selected = ref<any>(null)

let map: L.Map | null = null
let geoLayer: L.GeoJSON | null = null

function fmt(n: number | null) {
    return n == null ? '—' : n.toLocaleString('nl-NL')
}

async function loadMap() {
    loading.value = true
    error.value = false
    selected.value = null

    try {
        const res = await fetch(
            `${import.meta.env.VITE_API_URL}/map/constituencies?electionId=${props.electionId}`
        )

        const geojson: FeatureCollection = await res.json()

        if (!map) {
            map = L.map(mapContainer.value!).setView([52.2, 5.3], 7)
        }

        if (geoLayer) geoLayer.remove()

        geoLayer = L.geoJSON(geojson, {
            style: {
                color: '#15365F',
                weight: 1,
                fillColor: '#4B87B5',
                fillOpacity: 0.35
            },

            onEachFeature: (feature: any, layer: any) => {
                layer.on('click', () => {
                    selected.value = feature.properties

                    geoLayer?.eachLayer((l: any) => {
                        const isSelected =
                            l.feature?.properties?.id === feature.properties.id

                        l.setStyle({
                            fillOpacity: isSelected ? 0.75 : 0.25,
                            fillColor: isSelected ? '#C3A456' : '#4B87B5'
                        })
                    })
                })

                layer.on('mouseover', () => {
                    layer.setStyle({
                        fillOpacity: 0.65,
                        fillColor: '#C3A456'
                    })
                })

                layer.on('mouseout', () => {
                    layer.setStyle({
                        fillOpacity: 0.35,
                        fillColor: '#4B87B5'
                    })
                })
            }
        }).addTo(map)

        map.fitBounds(geoLayer.getBounds())

    } catch (e) {
        console.error(e)
        error.value = true
    } finally {
        loading.value = false
    }
}

onMounted(loadMap)
watch(() => props.electionId, loadMap)
</script>

<template>
    <div class="max-w-6xl mx-auto px-6 py-8 flex flex-col gap-6">

        <div v-if="error" class="text-red-500">
            Kon de kaart niet laden.
        </div>

        <div class="relative border rounded-xl overflow-hidden">
            <div ref="mapContainer" class="h-[560px] w-full" />

            <div v-if="loading" class="absolute inset-0 flex items-center justify-center">
                Laden...
            </div>
        </div>

        <div class="border rounded-xl p-6">
            <div v-if="selected">
                <h2 class="text-xl font-bold">{{ selected.name }}</h2>

                <div class="grid grid-cols-2 gap-4 mt-4">
                    <div>Uitgebracht: {{ fmt(selected.cast) }}</div>
                    <div>Geteld: {{ fmt(selected.totalCounted) }}</div>
                    <div>Ongeldig: {{ fmt(selected.invalidVotes) }}</div>
                    <div>Blanco: {{ fmt(selected.blankVotes) }}</div>
                </div>
            </div>

            <div v-else class="text-gray-500">
                Klik op een gebied op de kaart.
            </div>
        </div>
    </div>
</template>
