<script setup lang="ts">
/**
 * Leaflet map component that renders constituency GeoJSON data
 * and allows interactive selection of constituencies.
 *
 * Responsibilities:
 * - Fetch GeoJSON from backend
 * - Render map using Leaflet
 * - Handle user interaction (hover/click)
 * - Display selected constituency statistics
 */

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

/**
 * GeoJSON layer containing constituency polygons
 */
let geoLayer: L.GeoJSON | null = null

function fmt(n: number | null) {
    return n == null ? '—' : n.toLocaleString('nl-NL')
}

/**
 * Loads GeoJSON map data and renders it on the Leaflet map.
 *
 * Flow:
 * 1. Fetch GeoJSON from backend
 * 2. Initialize map if not already created
 * 3. Remove old layer if exists
 * 4. Render new GeoJSON layer
 * 5. Attach interaction handlers (click/hover)
 */
async function loadMap() {
    loading.value = true
    error.value = false
    selected.value = null

    try {
        const res = await fetch(
            `${import.meta.env.VITE_API_URL}/map/constituencies?electionId=${props.electionId}`
        )

        const geojson: FeatureCollection = await res.json()

        // Initialize map only once
        if (!map) {
            map = L.map(mapContainer.value!).setView([52.2, 5.3], 7)
        }

        if (geoLayer) geoLayer.remove()

        /**
         * Create GeoJSON layer with styling + interaction
         */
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

        // Fit map to GeoJSON bounds
        map.fitBounds(geoLayer.getBounds())

    } catch (e) {
        console.error(e)
        error.value = true
    } finally {
        loading.value = false
    }
}

/**
 * Lifecycle hook: initialize map on mount
 */
onMounted(loadMap)

/**
 * Watch electionId changes and reload map data
 */
watch(() => props.electionId, loadMap)
</script>
