<script setup lang="ts">
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import * as turf from '@turf/turf'
import constituencyData from './constituencyData'
import { onMounted, ref, watch, nextTick } from 'vue'

const props = defineProps<{ electionId: string }>()

const mapContainer = ref<HTMLElement | null>(null)
const loading      = ref(true)
const error        = ref(false)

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

function fmt(n: number | null): string {
  if (n === null || n === undefined) return '—'
  return n.toLocaleString('nl-NL')
}

async function loadConstituencies() {
  loading.value = true
  error.value = false
  selected.value = null

  try {
    // Fetch geojson once and cache it
      const res = await fetch(
          `/api/map/constituencies?electionId=${props.electionId}`
      )

      const geojson = await res.json()

      const grouped: Record<number, any[]> = {}

      for (const feature of geojson.features) {
          const name = feature.properties?.name
          const constituencyId = constituencyData.municipalities[name]

          if (!constituencyId) continue

          if (!grouped[constituencyId]) {
              grouped[constituencyId] = []
          }

          grouped[constituencyId].push(feature)
      }

      const mergedFeatures: any[] = []

      for (const [id, features] of Object.entries(grouped)) {
          if (!features || features.length === 0) continue

          let merged = features[0]

          for (let i = 1; i < features.length; i++) {
              try {
                  merged = turf.union(
                      turf.featureCollection([merged, features[i]])
                  )
              } catch (e) {
                  console.warn('union failed for', id, e)
              }
          }

          merged.properties = {
              constituencyId: Number(id),
              name: constituencyData.constituencies[id]
          }

          mergedFeatures.push(merged)
      }

    loading.value = false

    // Wait for Vue to render the map container before initialising Leaflet
    await nextTick()

    if (!map) {
      map = L.map(mapContainer.value!).setView([52.2, 5.3], 7)
      L.tileLayer('https://{s}.basemaps.cartocdn.com/light_all/{z}/{x}/{y}{r}.png', {
        attribution: '© <a href="https://carto.com/">CARTO</a>',
        subdomains: 'abcd',
        maxZoom: 19,
      }).addTo(map)
    }

    // Remove old layer before adding new one
    if (geoLayer) {
      geoLayer.remove()
      geoLayer = null
    }

      geoLayer = L.geoJSON(
          turf.featureCollection(mergedFeatures),
          {
              style: () => ({
                  color: '#15365F',
                  weight: 1,
                  fillColor: '#4B87B5',
                  fillOpacity: 0.35,
              }),
              onEachFeature: (feature: any, layer: any) => {
                  const props = feature.properties

                  layer.on('click', () => {
                      selected.value = {
                          name: props.name,
                          cast: props.cast,
                          totalCounted: props.totalCounted,
                          invalidVotes: props.invalidVotes,
                          blankVotes: props.blankVotes,
                      }
                  })

                  layer.on('mouseover', () =>
                      layer.setStyle({ fillOpacity: 0.65, fillColor: '#C3A456' })
                  )

                  layer.on('mouseout', () =>
                      layer.setStyle({ fillOpacity: 0.35, fillColor: '#4B87B5' })
                  )
              },
          }
      ).addTo(map)

    map.fitBounds(geoLayer.getBounds())
  } catch {
    loading.value = false
    error.value = true
  }
}

onMounted(loadConstituencies)
watch(() => props.electionId, loadConstituencies)
</script>

<template>
  <div class="max-w-6xl mx-auto px-6 py-8 flex flex-col gap-6">

    <!-- Error -->
    <div v-if="error" class="bg-[var(--color-error-bg)] border border-[var(--danger-border)] rounded-xl p-6 text-[var(--color-error-text)] text-sm text-center">
      <i class="fas fa-circle-exclamation mr-2" />
      Kon de kaartdata niet laden. Probeer de pagina te vernieuwen.
    </div>

    <!-- Map — always in the DOM so Leaflet can attach; overlay shows while loading -->
    <div class="rounded-xl overflow-hidden border border-[var(--color-border)] shadow-sm relative">
      <div ref="mapContainer" style="height: 560px; width: 100%;" />

      <!-- Loading overlay on top of the map -->
      <div
        v-if="loading"
        class="absolute inset-0 flex items-center justify-center gap-3 bg-[var(--surface-card)]/80 text-[var(--color-text-muted)] z-[999]"
      >
        <i class="fas fa-spinner fa-spin" />
        <span class="text-sm">Kaart laden…</span>
      </div>
    </div>

    <!-- Info panel -->
    <div class="bg-[var(--surface-card)] border border-[var(--color-border)] rounded-xl p-6 shadow-sm">

      <template v-if="selected">
        <div class="flex items-center gap-3 mb-5">
          <i class="fas fa-location-dot text-[var(--accent)]" />
          <h2 class="text-xl font-bold text-[var(--color-heading)] m-0">{{ selected.name }}</h2>
        </div>

        <div class="grid grid-cols-2 sm:grid-cols-4 gap-4">
          <div class="bg-[var(--surface)] border border-[var(--color-border)] rounded-xl p-4">
            <p class="text-xs font-semibold uppercase tracking-widest text-[var(--color-text-muted)] mb-1">Uitgebracht</p>
            <p class="text-2xl font-black tabular-nums text-[var(--color-heading)]">{{ fmt(selected.cast) }}</p>
          </div>
          <div class="bg-[var(--surface)] border border-[var(--color-border)] rounded-xl p-4">
            <p class="text-xs font-semibold uppercase tracking-widest text-[var(--color-text-muted)] mb-1">Geteld</p>
            <p class="text-2xl font-black tabular-nums text-[var(--color-heading)]">{{ fmt(selected.totalCounted) }}</p>
          </div>
          <div class="bg-[var(--surface)] border border-[var(--color-border)] rounded-xl p-4">
            <p class="text-xs font-semibold uppercase tracking-widest text-[var(--color-text-muted)] mb-1">Ongeldig</p>
            <p class="text-2xl font-black tabular-nums text-[var(--color-heading)]">{{ fmt(selected.invalidVotes) }}</p>
          </div>
          <div class="bg-[var(--surface)] border border-[var(--color-border)] rounded-xl p-4">
            <p class="text-xs font-semibold uppercase tracking-widest text-[var(--color-text-muted)] mb-1">Blanco</p>
            <p class="text-2xl font-black tabular-nums text-[var(--color-heading)]">{{ fmt(selected.blankVotes) }}</p>
          </div>
        </div>
      </template>

      <div v-else class="flex items-center gap-3 text-[var(--color-text-muted)]">
        <i class="fas fa-hand-pointer text-[var(--accent)]" />
        <p class="text-sm">Klik op een gemeente op de kaart om stemgegevens te bekijken.</p>
      </div>

    </div>

  </div>
</template>
