<script setup lang="ts">
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import { onMounted, ref, watch, nextTick } from 'vue'
import { getConstituenciesByElection } from '@/services/constituencyService'
import { useDarkMode } from '@/composables/useDarkMode'
import type { Constituency } from '@/types'

const props = defineProps<{ electionId: string }>()
const { isDark } = useDarkMode()

const mapContainer = ref<HTMLElement | null>(null)
const selected     = ref<Constituency | { name: string; cast: null; totalCounted: null; invalidVotes: null; blankVotes: null } | null>(null)
const loading      = ref(true)
const error        = ref(false)

let map: L.Map | null = null
let tileLayer: L.TileLayer | null = null
let geoLayer: L.GeoJSON | null = null
let gemeentenCache: any = null
let selectedLayer: any = null

function tileUrl() {
  return isDark.value
    ? 'https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png'
    : 'https://{s}.basemaps.cartocdn.com/light_all/{z}/{x}/{y}{r}.png'
}

function polyStyle() {
  return isDark.value
    ? { color: '#5BA3D0', weight: 1, fillColor: '#2E6E9E', fillOpacity: 0.5 }
    : { color: '#15365F', weight: 1, fillColor: '#4B87B5', fillOpacity: 0.35 }
}

function hoverFill() {
  return isDark.value ? '#D4AF5A' : '#C3A456'
}

const normalize = (s: string) => s?.toLowerCase().replace(/[^a-z]/g, '')

function fmt(n: number | null): string {
  if (n === null || n === undefined) return '—'
  return n.toLocaleString('nl-NL')
}

async function loadConstituencies() {
  loading.value = true
  error.value = false
  selected.value = null
  selectedLayer = null

  try {
    // Fetch geojson once and cache it
    if (!gemeentenCache) {
      const res = await fetch('/gemeente.geojson')
      gemeentenCache = await res.json()
    }

    const constituencies = await getConstituenciesByElection(props.electionId)

    loading.value = false

    // Wait for Vue to render the map container before initialising Leaflet
    await nextTick()

    if (!map) {
      map = L.map(mapContainer.value!).setView([52.2, 5.3], 7)
      tileLayer = L.tileLayer(tileUrl(), {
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

    geoLayer = L.geoJSON(gemeentenCache, {
      style: polyStyle,
      onEachFeature: (feature: any, layer: any) => {
        const geoName = feature.properties?.statnaam
        const match   = constituencies.find(
          (c: Constituency) => normalize(c.name) === normalize(geoName)
        )

        layer.on('click', () => {
          selected.value = match ?? {
            name: geoName,
            cast: null,
            totalCounted: null,
            invalidVotes: null,
            blankVotes: null,
          }

          // Reset previously selected layer back to default style
          if (selectedLayer && selectedLayer !== layer) {
            selectedLayer.setStyle(polyStyle())
          }

          // Highlight the clicked region and keep it highlighted
          selectedLayer = layer
          layer.setStyle({ fillOpacity: 0.85, fillColor: hoverFill() })

          // Zoom the map to fit the clicked constituency
          map!.fitBounds(layer.getBounds(), { padding: [60, 60], maxZoom: 12 })
        })
        layer.on('mouseover', () => {
          if (layer !== selectedLayer) layer.setStyle({ fillOpacity: 0.7, fillColor: hoverFill() })
        })
        layer.on('mouseout',  () => {
          if (layer !== selectedLayer) layer.setStyle(polyStyle())
        })
      },
    }).addTo(map)

    map.fitBounds(geoLayer.getBounds())
  } catch {
    loading.value = false
    error.value = true
  }
}

onMounted(loadConstituencies)
watch(() => props.electionId, loadConstituencies)

watch(isDark, () => {
  if (!map) return
  if (tileLayer) { tileLayer.remove() }
  tileLayer = L.tileLayer(tileUrl(), {
    attribution: '© <a href="https://carto.com/">CARTO</a>',
    subdomains: 'abcd',
    maxZoom: 19,
  }).addTo(map)
  if (geoLayer) { geoLayer.setStyle(polyStyle()) }
})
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
