<script setup lang="ts">
import { computed, ref } from 'vue'
import { useDarkMode } from '@/composables/useDarkMode'

const { isDark } = useDarkMode()

interface PartyResult {
  name: string
  shortName: string
  seats: number
  color: string
  position: number
}

// TK2023 official results — ordered left → right politically
const PARTIES: PartyResult[] = [
  { name: 'Socialistische Partij',                   shortName: 'SP',      seats: 5,  color: '#EE0000', position: 0.05 },
  { name: 'GroenLinks-PvdA',                         shortName: 'GL-PvdA', seats: 25, color: '#73A424', position: 0.13 },
  { name: 'Partij voor de Dieren',                   shortName: 'PvdD',    seats: 3,  color: '#006E2E', position: 0.22 },
  { name: 'Volt',                                    shortName: 'Volt',    seats: 2,  color: '#502379', position: 0.28 },
  { name: 'Democraten 66',                           shortName: 'D66',     seats: 9,  color: '#01A550', position: 0.34 },
  { name: 'ChristenUnie',                            shortName: 'CU',      seats: 3,  color: '#00A3E0', position: 0.42 },
  { name: 'DENK',                                    shortName: 'DENK',    seats: 3,  color: '#38A3A5', position: 0.47 },
  { name: 'Christen-Democratisch Appèl',             shortName: 'CDA',     seats: 5,  color: '#007B5F', position: 0.53 },
  { name: 'BoerBurgerBeweging',                      shortName: 'BBB',     seats: 7,  color: '#97C038', position: 0.58 },
  { name: 'Nieuw Sociaal Contract',                  shortName: 'NSC',     seats: 20, color: '#1A365D', position: 0.63 },
  { name: 'Volkspartij voor Vrijheid en Democratie', shortName: 'VVD',     seats: 24, color: '#FF7000', position: 0.73 },
  { name: 'Staatkundig Gereformeerde Partij',        shortName: 'SGP',     seats: 3,  color: '#E17000', position: 0.83 },
  { name: 'Forum voor Democratie',                   shortName: 'FvD',     seats: 3,  color: '#8B0000', position: 0.88 },
  { name: 'JA21',                                    shortName: 'JA21',    seats: 1,  color: '#001A6B', position: 0.93 },
  { name: 'Partij voor de Vrijheid',                 shortName: 'PVV',     seats: 37, color: '#003082', position: 0.98 },
]

const TOTAL_SEATS = 150
const CX = 320
const CY = 345

// 4 rows give more breathing room; radii are spaced 43 px apart
const ROW_RADII = [115, 158, 201, 244]

function distributeSeats(): number[] {
  const total = ROW_RADII.reduce((a, b) => a + b, 0)
  const counts = ROW_RADII.map((r) => Math.round((r / total) * TOTAL_SEATS))
  const diff = TOTAL_SEATS - counts.reduce((a, b) => a + b, 0)
  counts[counts.length - 1]! += diff
  return counts
}

interface SeatDot {
  x: number
  y: number
  color: string
  party: string
  partyFull: string
}

const seatsPerRow = distributeSeats()

// Build sorted seat list (left → right)
const sortedParties = [...PARTIES].sort((a, b) => a.position - b.position)

const seatList: Array<{ color: string; party: string; partyFull: string }> = []
for (const p of sortedParties) {
  for (let i = 0; i < p.seats; i++) {
    seatList.push({ color: p.color, party: p.shortName, partyFull: p.name })
  }
}

const dots = computed<SeatDot[]>(() => {
  const result: SeatDot[] = []
  let seatIdx = 0
  for (let row = 0; row < ROW_RADII.length; row++) {
    const r = ROW_RADII[row]!
    const n = seatsPerRow[row]!
    const padding = 0.10 // radians of empty space at each end of the arc
    for (let i = 0; i < n; i++) {
      const angle = Math.PI - padding - ((i / (n - 1)) * (Math.PI - padding * 2))
      const x = CX + r * Math.cos(angle)
      const y = CY - r * Math.sin(angle)
      const seat = seatList[seatIdx++] ?? { color: '#ccc', party: '', partyFull: '' }
      result.push({ x, y, color: seat.color, party: seat.party, partyFull: seat.partyFull })
    }
  }
  return result
})

// HTML tooltip (positioned relative to the container div)
const containerRef = ref<HTMLDivElement | null>(null)
const tooltip = ref<{ x: number; y: number; text: string; color: string } | null>(null)

function showTooltip(e: MouseEvent, dot: SeatDot) {
  if (!containerRef.value) return
  const rect = containerRef.value.getBoundingClientRect()
  tooltip.value = {
    x: e.clientX - rect.left,
    y: e.clientY - rect.top,
    text: dot.partyFull,
    color: dot.color,
  }
}
function hideTooltip() { tooltip.value = null }

// Brighten very dark party colors so they're visible on the dark navy background
const DARK_OVERRIDES: Record<string, string> = {
  '#003082': '#5b82d4',  // PVV: near-black navy → medium blue
  '#001A6B': '#4a6cc4',  // JA21: near-black navy → medium blue
  '#1A365D': '#4a7aaa',  // NSC: dark navy → muted steel-blue
  '#8B0000': '#c44444',  // FvD: very dark red → medium red
}

function dotColor(hex: string): string {
  return isDark.value ? (DARK_OVERRIDES[hex.toUpperCase()] ?? DARK_OVERRIDES[hex] ?? hex) : hex
}

// Legend — biggest party first
const legend = computed(() => [...PARTIES].sort((a, b) => b.seats - a.seats))
</script>

<template>
  <section class="bg-[var(--surface)] py-20 px-6">
    <div class="max-w-5xl mx-auto flex flex-col items-center gap-14">

      <!-- heading -->
      <div class="text-center">
        <span class="inline-block mb-4 px-3 py-1 rounded-full text-xs font-bold uppercase tracking-widest bg-[var(--primary-tint)] text-[var(--primary-text)]">
          Tweede Kamer · 22 november 2023
        </span>
        <h2 class="text-4xl font-bold text-[var(--primary-text)] mb-3">Zetelverdeling</h2>
        <p class="text-[var(--color-text-muted)] text-base max-w-md mx-auto">
          {{ TOTAL_SEATS }} zetels verdeeld over {{ PARTIES.length }} partijen.
          Beweeg over een zetel voor meer informatie.
        </p>
      </div>

      <!-- hemicycle -->
      <div ref="containerRef" class="relative w-full max-w-[640px]">
        <svg viewBox="0 0 640 365" class="w-full" aria-label="Hemicycle zetelverdeling TK2023">

          <!-- subtle guide arc along the outermost row -->
          <path
            d="M 76 345 A 244 244 0 0 1 564 345"
            fill="none"
            :stroke="isDark ? 'rgba(255,255,255,0.10)' : '#e2e8f0'"
            stroke-width="1"
            stroke-dasharray="3 5"
          />

          <!-- floor line -->
          <line x1="66" y1="345" x2="574" y2="345"
                :stroke="isDark ? 'rgba(255,255,255,0.18)' : '#cbd5e1'"
                stroke-width="1.5" stroke-linecap="round" />

          <!-- seat dots — r=6 for comfortable size & spacing -->
          <circle
            v-for="(dot, i) in dots"
            :key="i"
            :cx="dot.x"
            :cy="dot.y"
            r="6"
            :fill="dotColor(dot.color)"
            class="cursor-pointer transition-opacity hover:opacity-70"
            @mouseenter="showTooltip($event, dot)"
            @mouseleave="hideTooltip"
          />

          <!-- centre: seat count -->
          <text
            x="320" y="317"
            text-anchor="middle"
            font-size="30"
            font-weight="700"
            fill="var(--primary-text)"
            font-family="sans-serif"
          >150</text>
          <text
            x="320" y="336"
            text-anchor="middle"
            font-size="9"
            fill="#94a3b8"
            font-family="sans-serif"
            letter-spacing="2.5"
          >ZETELS</text>
        </svg>

        <!-- tooltip overlay -->
        <div
          v-if="tooltip"
          class="pointer-events-none absolute z-20 flex items-center gap-2 bg-gray-900/90 text-white text-xs font-semibold px-3 py-1.5 rounded-lg shadow-lg whitespace-nowrap"
          :style="{
            left: tooltip.x + 'px',
            top: (tooltip.y - 10) + 'px',
            transform: 'translate(-50%, -100%)',
          }"
        >
          <span class="w-2 h-2 rounded-full shrink-0" :style="{ backgroundColor: tooltip.color }" />
          {{ tooltip.text }}
        </div>
      </div>

      <!-- legend grid -->
      <div class="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-5 gap-3 w-full">
        <div
          v-for="party in legend"
          :key="party.shortName"
          class="flex items-center gap-3 bg-[var(--surface-card)] rounded-xl px-3 py-3 border border-[var(--color-border)] shadow-sm hover:shadow-md transition-shadow"
          :style="{ borderLeftColor: dotColor(party.color), borderLeftWidth: '3px' }"
        >
          <div class="flex-1 min-w-0">
            <p class="text-xs font-bold text-[var(--color-heading)] truncate">{{ party.shortName }}</p>
            <p class="text-[10px] text-[var(--color-text-muted)] mt-0.5">{{ party.seats }} zetels</p>
          </div>
          <span
            class="shrink-0 w-7 h-7 rounded-full flex items-center justify-center text-[10px] font-bold text-white leading-none"
            :style="{ backgroundColor: dotColor(party.color) }"
          >{{ party.seats }}</span>
        </div>
      </div>

    </div>
  </section>
</template>
