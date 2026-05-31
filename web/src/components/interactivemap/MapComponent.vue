<script setup lang="ts">
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import * as turf from '@turf/turf'
import constituencyData from './constituencyData'
import { onMounted, ref, watch, nextTick } from 'vue'
import type { Feature, FeatureCollection, Geometry } from 'geojson'

const props = defineProps<{ electionId: string }>()

const mapContainer = ref<HTMLElement | null>(null)
const loading = ref(true)
const error = ref(false)

type SelectedConstituency = {
    name: string
    cast: number | null
    totalCounted: number | null
    invalidVotes: number | null
    blankVotes: number | null
}

const selected = ref<SelectedConstituency | null>(null)

let map: L.Map | null = null
let geoLayer: L.GeoJSON | null = null

function fmt(n: number | null) {
    return n == null ? '—' : n.toLocaleString('nl-NL')
}

async function loadConstituencies() {
    loading.value = true
    error.value = false
    selected.value = null

    try {
        const res = await fetch(
            `${import.meta.env.VITE_API_URL}/map/constituencies?electionId=${props.electionId}`
        )
        const geojson: FeatureCollection = await res.json()

        console.log("Aantal features:", geojson.features.length)
        console.log("Eerste feature:", geojson.features[0])

        const municipalities = constituencyData.municipalities as Record<string, number>

        const grouped: Record<number, Feature[]> = {}

        let matched = 0
        let unmatched = 0


        for (const feature of geojson.features) {
            const name = feature.properties?.name

            if (!name) {
                unmatched++
                continue
            }

            const id = municipalities[name]

            if (!id) {
                console.log("Niet gevonden:", name)
                unmatched++
                continue
            }

            matched++

            if (!grouped[id]) grouped[id] = []
            grouped[id].push(feature)
        }

        console.log("Matched:", matched)
        console.log("Unmatched:", unmatched)
        console.log("Aantal kieskringen:", Object.keys(grouped).length)
        console.log(grouped)

        const mergedFeatures: Feature<Geometry>[] = []

        for (const [idStr, features] of Object.entries(grouped)) {
            if (!features.length) continue

            let merged: any = features[0]

            for (let i = 1; i < features.length; i++) {
                const result = turf.union(
                    turf.featureCollection([merged, features[i]])
                )
                if (result) merged = result
            }

            merged.properties = {
                constituencyId: Number(idStr),
                name: (constituencyData.constituencies as Record<number, string>)[Number(idStr)]
            }

            mergedFeatures.push(merged)
        }

        await nextTick()

        if (!map) {
            map = L.map(mapContainer.value!).setView([52.2, 5.3], 7)

            L.tileLayer(
                'https://{s}.basemaps.cartocdn.com/light_all/{z}/{x}/{y}{r}.png',
                {
                    attribution: '© CARTO',
                    maxZoom: 19
                }
            ).addTo(map)
        }

        if (geoLayer) geoLayer.remove()

        geoLayer = L.geoJSON(turf.featureCollection(mergedFeatures), {
            style: () => ({
                color: '#15365F',
                weight: 1,
                fillColor: '#4B87B5',
                fillOpacity: 0.35
            }),
            onEachFeature: (feature: any, layer: any) => {
                layer.on('click', () => {
                    const p = feature.properties
                    selected.value = {
                        name: p.name,
                        cast: p.cast,
                        totalCounted: p.totalCounted,
                        invalidVotes: p.invalidVotes,
                        blankVotes: p.blankVotes
                    }
                })

                layer.on('mouseover', () =>
                    layer.setStyle({ fillOpacity: 0.65, fillColor: '#C3A456' })
                )

                layer.on('mouseout', () =>
                    layer.setStyle({ fillOpacity: 0.35, fillColor: '#4B87B5' })
                )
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

onMounted(loadConstituencies)
watch(() => props.electionId, loadConstituencies)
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
